package com.sqx.common.redis.local;

import org.redisson.api.RAtomicLong;
import org.redisson.api.RBatch;
import org.redisson.api.RBucket;
import org.redisson.api.RBucketAsync;
import org.redisson.api.RKeys;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.time.Duration;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * sqx.redis.open=false 时的进程内 Redis 替代实现（本地联调，无需外部 Redis）。
 */
public final class InMemoryRedisson {

    private InMemoryRedisson() {
    }

    public static RedissonClient createClient() {
        Store store = new Store();
        InvocationHandler handler = (proxy, method, args) -> dispatch(store, method, args);
        return (RedissonClient) Proxy.newProxyInstance(
                RedissonClient.class.getClassLoader(),
                new Class<?>[]{RedissonClient.class},
                handler
        );
    }

    private static Object dispatch(Store store, Method method, String name, Object[] args) {
        switch (name) {
            case "getBucket":
                return bucket(store, (String) args[0]);
            case "getAtomicLong":
                return atomicLong(store, (String) args[0]);
            case "getLock":
                return lock(store, (String) args[0]);
            case "getKeys":
                return keys(store);
            case "createBatch":
                return batch(store);
            case "shutdown":
            case "shutdownAsync":
                store.clear();
                return null;
            case "isShutdown":
            case "isShuttingDown":
                return false;
            case "getId":
                return "in-memory-redisson";
            default:
                throw new UnsupportedOperationException("本地内存 Redis 未实现: " + name);
        }
    }

    private static Object dispatch(Store store, Method method, Object[] args) {
        return dispatch(store, method, method.getName(), args);
    }

    private static RBucket<Object> bucket(Store store, String key) {
        return (RBucket<Object>) Proxy.newProxyInstance(
                RBucket.class.getClassLoader(),
                new Class<?>[]{RBucket.class},
                (proxy, method, args) -> bucketOp(store, key, method.getName(), args)
        );
    }

    private static Object bucketOp(Store store, String key, String name, Object[] args) {
        switch (name) {
            case "get":
                return store.getValue(key);
            case "set":
                store.putValue(key, args[0], -1L);
                return null;
            case "setAndKeepTTL":
                store.putValue(key, args[0], store.getExpireAt(key));
                return null;
            case "delete":
                store.remove(key);
                return true;
            case "isExists":
                return store.contains(key);
            case "expire":
                if (args[0] instanceof Duration) {
                    store.expire(key, (Duration) args[0]);
                } else if (args.length >= 2) {
                    store.expire(key, toMillis(((Number) args[0]).longValue(), (TimeUnit) args[1]));
                }
                return true;
            case "remainTimeToLive":
                return store.remainTimeToLive(key);
            case "setIfAbsent":
                if (store.contains(key)) {
                    return false;
                }
                if (args.length == 2 && args[1] instanceof Duration) {
                    store.putValue(key, args[0], System.currentTimeMillis() + ((Duration) args[1]).toMillis());
                } else {
                    store.putValue(key, args[0], -1L);
                }
                return true;
            case "setIfExists":
                if (!store.contains(key)) {
                    return false;
                }
                store.putValue(key, args[0], store.getExpireAt(key));
                return true;
            case "getName":
                return key;
            case "addListener":
            case "removeListener":
                return null;
            default:
                throw new UnsupportedOperationException("本地内存 Redis Bucket 未实现: " + name);
        }
    }

    private static RAtomicLong atomicLong(Store store, String key) {
        return (RAtomicLong) Proxy.newProxyInstance(
                RAtomicLong.class.getClassLoader(),
                new Class<?>[]{RAtomicLong.class},
                (proxy, method, args) -> atomicOp(store, key, method.getName(), args)
        );
    }

    private static Object atomicOp(Store store, String key, String name, Object[] args) {
        AtomicLong value = store.atomic(key);
        switch (name) {
            case "get":
                return value.get();
            case "set":
                value.set(((Number) args[0]).longValue());
                return null;
            case "incrementAndGet":
                return value.incrementAndGet();
            case "decrementAndGet":
                return value.decrementAndGet();
            case "getAndIncrement":
                return value.getAndIncrement();
            case "getAndDecrement":
                return value.getAndDecrement();
            case "getName":
                return key;
            default:
                throw new UnsupportedOperationException("本地内存 Redis AtomicLong 未实现: " + name);
        }
    }

    private static RLock lock(Store store, String key) {
        ReentrantLock lock = store.lock(key);
        return (RLock) Proxy.newProxyInstance(
                RLock.class.getClassLoader(),
                new Class<?>[]{RLock.class},
                (proxy, method, args) -> lockOp(lock, method.getName(), args)
        );
    }

    private static Object lockOp(ReentrantLock lock, String name, Object[] args) {
        switch (name) {
            case "lock":
                lock.lock();
                return null;
            case "unlock":
                lock.unlock();
                return null;
            case "tryLock":
                if (args == null || args.length == 0) {
                    return lock.tryLock();
                }
                if (args.length == 2 && args[1] instanceof TimeUnit) {
                    try {
                        return lock.tryLock(((Number) args[0]).longValue(), (TimeUnit) args[1]);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return false;
                    }
                }
                return lock.tryLock();
            case "isLocked":
                return lock.isLocked();
            case "isHeldByCurrentThread":
                return lock.isHeldByCurrentThread();
            case "getName":
                return "in-memory-lock";
            default:
                throw new UnsupportedOperationException("本地内存 Redis Lock 未实现: " + name);
        }
    }

    private static RKeys keys(Store store) {
        return (RKeys) Proxy.newProxyInstance(
                RKeys.class.getClassLoader(),
                new Class<?>[]{RKeys.class},
                (proxy, method, args) -> keysOp(store, method.getName(), args)
        );
    }

    private static Object keysOp(Store store, String name, Object[] args) {
        switch (name) {
            case "countExists":
                int count = 0;
                for (Object key : args) {
                    if (store.contains(String.valueOf(key))) {
                        count++;
                    }
                }
                return (long) count;
            case "deleteByPattern":
                store.deleteByPattern(String.valueOf(args[0]));
                return 0L;
            case "getKeysStreamByPattern":
                return store.keysByPattern(String.valueOf(args[0]));
            case "getKeys":
                return store.allKeys();
            default:
                throw new UnsupportedOperationException("本地内存 Redis Keys 未实现: " + name);
        }
    }

    private static RBatch batch(Store store) {
        BatchContext ctx = new BatchContext(store);
        RBatch batch = (RBatch) Proxy.newProxyInstance(
                RBatch.class.getClassLoader(),
                new Class<?>[]{RBatch.class},
                (proxy, method, args) -> batchOp(ctx, method.getName(), args)
        );
        ctx.batch = batch;
        return batch;
    }

    private static Object batchOp(BatchContext ctx, String name, Object[] args) {
        switch (name) {
            case "getBucket":
                return bucketAsync(ctx, (String) args[0]);
            case "execute":
                ctx.run();
                return null;
            case "discard":
                ctx.tasks.clear();
                return null;
            default:
                throw new UnsupportedOperationException("本地内存 Redis Batch 未实现: " + name);
        }
    }

    private static RBucketAsync<Object> bucketAsync(BatchContext ctx, String key) {
        return (RBucketAsync<Object>) Proxy.newProxyInstance(
                RBucketAsync.class.getClassLoader(),
                new Class<?>[]{RBucketAsync.class},
                (proxy, method, args) -> bucketAsyncOp(ctx, key, method.getName(), args)
        );
    }

    private static Object bucketAsyncOp(BatchContext ctx, String key, String name, Object[] args) {
        switch (name) {
            case "setAsync":
                ctx.tasks.add(() -> ctx.store.putValue(key, args[0], -1L));
                return null;
            case "expireAsync":
                if (args[0] instanceof Duration) {
                    Duration duration = (Duration) args[0];
                    ctx.tasks.add(() -> ctx.store.expire(key, duration));
                }
                return null;
            case "deleteAsync":
                ctx.tasks.add(() -> ctx.store.remove(key));
                return null;
            case "getName":
                return key;
            default:
                throw new UnsupportedOperationException("本地内存 Redis BucketAsync 未实现: " + name);
        }
    }

    private static long toMillis(long time, TimeUnit unit) {
        return unit.toMillis(time);
    }

    private static final class BatchContext {
        private final Store store;
        private final java.util.List<Runnable> tasks = new java.util.ArrayList<>();
        private RBatch batch;

        private BatchContext(Store store) {
            this.store = store;
        }

        private void run() {
            for (Runnable task : tasks) {
                task.run();
            }
            tasks.clear();
        }
    }

    private static final class Store {
        private final Map<String, Entry> buckets = new ConcurrentHashMap<>();
        private final Map<String, AtomicLong> atomics = new ConcurrentHashMap<>();
        private final Map<String, ReentrantLock> locks = new ConcurrentHashMap<>();

        private Object getValue(String key) {
            Entry entry = buckets.get(key);
            if (entry == null || entry.isExpired()) {
                buckets.remove(key);
                return null;
            }
            return entry.value;
        }

        private void putValue(String key, Object value, long expireAtMillis) {
            buckets.put(key, new Entry(value, expireAtMillis));
        }

        private long getExpireAt(String key) {
            Entry entry = buckets.get(key);
            return entry == null ? -1L : entry.expireAtMillis;
        }

        private boolean contains(String key) {
            Entry entry = buckets.get(key);
            if (entry == null) {
                return false;
            }
            if (entry.isExpired()) {
                buckets.remove(key);
                return false;
            }
            return true;
        }

        private void remove(String key) {
            buckets.remove(key);
        }

        private void expire(String key, Duration duration) {
            Entry entry = buckets.get(key);
            if (entry != null) {
                entry.expireAtMillis = System.currentTimeMillis() + duration.toMillis();
            }
        }

        private void expire(String key, long ttlMillis) {
            Entry entry = buckets.get(key);
            if (entry != null) {
                entry.expireAtMillis = System.currentTimeMillis() + ttlMillis;
            }
        }

        private long remainTimeToLive(String key) {
            Entry entry = buckets.get(key);
            if (entry == null || entry.expireAtMillis < 0) {
                return -1L;
            }
            long remain = entry.expireAtMillis - System.currentTimeMillis();
            return Math.max(remain, 0L);
        }

        private AtomicLong atomic(String key) {
            return atomics.computeIfAbsent(key, k -> new AtomicLong(0L));
        }

        private ReentrantLock lock(String key) {
            return locks.computeIfAbsent(key, k -> new ReentrantLock());
        }

        private void deleteByPattern(String pattern) {
            Pattern compiled = Pattern.compile(globToRegex(pattern));
            buckets.keySet().removeIf(key -> compiled.matcher(key).matches());
        }

        private Stream<String> keysByPattern(String pattern) {
            Pattern compiled = Pattern.compile(globToRegex(pattern));
            return buckets.keySet().stream().filter(key -> compiled.matcher(key).matches());
        }

        private Collection<String> allKeys() {
            return buckets.keySet();
        }

        private void clear() {
            buckets.clear();
            atomics.clear();
            locks.clear();
        }

        private static String globToRegex(String glob) {
            StringBuilder regex = new StringBuilder("^");
            for (int i = 0; i < glob.length(); i++) {
                char c = glob.charAt(i);
                if (c == '*') {
                    regex.append(".*");
                } else if (c == '?') {
                    regex.append('.');
                } else if ("\\.[]{}()+-^$|".indexOf(c) >= 0) {
                    regex.append('\\').append(c);
                } else {
                    regex.append(c);
                }
            }
            regex.append('$');
            return regex.toString();
        }
    }

    private static final class Entry {
        private final Object value;
        private long expireAtMillis;

        private Entry(Object value, long expireAtMillis) {
            this.value = value;
            this.expireAtMillis = expireAtMillis;
        }

        private boolean isExpired() {
            return expireAtMillis > 0 && System.currentTimeMillis() > expireAtMillis;
        }
    }
}
