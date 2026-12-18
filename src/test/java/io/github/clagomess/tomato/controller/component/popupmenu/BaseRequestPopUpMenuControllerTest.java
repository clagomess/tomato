package io.github.clagomess.tomato.controller.component.popupmenu;

import io.github.clagomess.tomato.dto.data.RequestDto;
import io.github.clagomess.tomato.dto.data.TomatoID;
import io.github.clagomess.tomato.dto.tree.CollectionTreeDto;
import io.github.clagomess.tomato.io.repository.RepositoryStubs;
import io.github.clagomess.tomato.io.repository.RequestRepository;
import io.github.clagomess.tomato.io.repository.TreeRepository;
import io.github.clagomess.tomato.publisher.RequestPublisher;
import io.github.clagomess.tomato.publisher.key.ParentCollectionKey;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;

import static io.github.clagomess.tomato.controller.component.popupmenu.BaseRequestPopUpMenuController.DUPLICATE_PREFIX;
import static io.github.clagomess.tomato.publisher.base.EventTypeEnum.INSERTED;
import static org.junit.jupiter.api.Assertions.*;

class BaseRequestPopUpMenuControllerTest extends RepositoryStubs {
    private final RequestRepository requestRepository = new RequestRepository();
    private final TreeRepository treeRepository = new TreeRepository();

    @Test
    void duplicate() throws IOException {
        var request = new RequestDto();
        var result = requestRepository.save(mockDataDir, request);
        CollectionTreeDto collectionTree = new CollectionTreeDto();
        collectionTree.setId(new TomatoID("aaaaaaaa"));
        collectionTree.setPath(result.getParentFile());
        var head = treeRepository.getRequestList(collectionTree)
                .filter(item -> item.getId().equals(request.getId()))
                .findFirst()
                .orElseThrow();

        var hasPublished = new AtomicBoolean(false);

        RequestPublisher.getInstance().getOnParentCollectionChange()
                .addListener(new ParentCollectionKey(new TomatoID("aaaaaaaa")), event -> {
                    hasPublished.set(true);

                    assertEquals(INSERTED, event.getType());
                    Assertions.assertThat(event.getEvent().getId())
                            .isNotEqualTo(head.getId());
                    Assertions.assertThat(event.getEvent().getName())
                            .contains(DUPLICATE_PREFIX);

                    Assertions.assertThat(event.getEvent().getPath())
                            .isFile()
                            .isNotEqualTo(head.getPath());

                    assertNotSame(head, event.getEvent());
                });

        var controller = new BaseRequestPopUpMenuController();
        controller.duplicate(head);

        assertTrue(hasPublished.get());
    }
}
