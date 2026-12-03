package com.sqx.app.base.user.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 管理端列表按用户筛选、批量补全用户昵称/手机号
 */
@Component
public class AdminUserQuerySupport {

    @Resource
    private IUserService iUserService;

    public static final class UserFilterResult {
        private final boolean emptyPage;
        private final Set<Long> userIds;

        private UserFilterResult(boolean emptyPage, Set<Long> userIds) {
            this.emptyPage = emptyPage;
            this.userIds = userIds;
        }

        public boolean isEmptyPage() {
            return emptyPage;
        }

        public Set<Long> getUserIds() {
            return userIds;
        }
    }

    public UserFilterResult resolveFilter(Long userId, String userPhone) {
        if (userId != null) {
            return new UserFilterResult(false, Collections.singleton(userId));
        }
        if (StringUtils.isNotBlank(userPhone)) {
            List<UserEntity> users = iUserService.list(new LambdaQueryWrapper<UserEntity>()
                    .eq(UserEntity::getPhone, userPhone.trim()));
            if (CollectionUtils.isEmpty(users)) {
                return new UserFilterResult(true, Collections.emptySet());
            }
            Set<Long> userIds = users.stream().map(UserEntity::getUserId).collect(Collectors.toSet());
            return new UserFilterResult(false, userIds);
        }
        return new UserFilterResult(false, null);
    }

    public Map<Long, UserEntity> loadUserMap(Collection<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        Set<Long> ids = userIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        List<UserEntity> users = iUserService.listByIds(ids);
        Map<Long, UserEntity> userMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(users)) {
            for (UserEntity user : users) {
                userMap.put(user.getUserId(), user);
            }
        }
        return userMap;
    }

    public <T> Map<Long, UserEntity> loadUserMap(List<T> records, Function<T, Long> userIdGetter) {
        if (CollectionUtils.isEmpty(records)) {
            return Collections.emptyMap();
        }
        Set<Long> userIds = records.stream()
                .map(userIdGetter)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        return loadUserMap(userIds);
    }

    public void fillUserFields(UserEntity user, UserBrief target) {
        if (user == null || target == null) {
            return;
        }
        target.setUserName(user.getUserName());
        target.setUserPhone(user.getPhone());
    }

    public interface UserBrief {
        Long getUserId();

        void setUserName(String userName);

        void setUserPhone(String userPhone);
    }
}
