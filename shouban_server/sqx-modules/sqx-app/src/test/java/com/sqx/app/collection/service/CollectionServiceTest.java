package com.sqx.app.collection.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.collection.db.service.IUserCollectionService;
import com.sqx.app.collection.domain.bo.CollectionCheckBo;
import com.sqx.app.collection.domain.bo.CollectionListBo;
import com.sqx.app.collection.domain.bo.CollectionToggleBo;
import com.sqx.app.collection.domain.entity.UserCollection;
import com.sqx.app.collection.service.impl.CollectionServiceImpl;
import com.sqx.app.support.BaseUnitTest;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class CollectionServiceTest extends BaseUnitTest {

    @InjectMocks
    private CollectionServiceImpl collectionService;

    @Mock
    private IUserCollectionService iUserCollectionService;

    @BeforeClass
    public static void initEntity() {
        initTableInfo(UserCollection.class);
    }

    @Test
    public void should_collect_when_toggleOnNewTarget() {
        when(iUserCollectionService.getOne(any())).thenReturn(null);
        when(iUserCollectionService.save(any(UserCollection.class))).thenReturn(true);

        CollectionToggleBo bo = new CollectionToggleBo();
        bo.setTargetType(1);
        bo.setTargetId(99L);
        Map<String, Boolean> result = collectionService.toggle(1L, bo);

        assertTrue(result.get("collected"));
        verify(iUserCollectionService).save(any(UserCollection.class));
    }

    @Test
    public void should_uncollect_when_toggleExisting() {
        UserCollection existing = new UserCollection();
        existing.setId(5L);
        when(iUserCollectionService.getOne(any())).thenReturn(existing);
        when(iUserCollectionService.removeById(5L)).thenReturn(true);

        CollectionToggleBo bo = new CollectionToggleBo();
        bo.setTargetType(2);
        bo.setTargetId(10L);
        Map<String, Boolean> result = collectionService.toggle(1L, bo);

        assertFalse(result.get("collected"));
        verify(iUserCollectionService).removeById(5L);
    }

    @Test
    public void should_returnCollected_when_checkExists() {
        when(iUserCollectionService.count(any())).thenReturn(1L);

        CollectionCheckBo bo = new CollectionCheckBo();
        bo.setTargetType(1);
        bo.setTargetId(1L);
        assertTrue(collectionService.check(1L, bo).get("collected"));
    }

    @Test
    public void should_returnEmptyPage_when_noCollections() {
        when(iUserCollectionService.page(any(), any())).thenReturn(new Page<>());

        CollectionListBo bo = new CollectionListBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        IPage<?> page = collectionService.list(1L, bo);
        assertEquals(0, page.getRecords().size());
    }
}
