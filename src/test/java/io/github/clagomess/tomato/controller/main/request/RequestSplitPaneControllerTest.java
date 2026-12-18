package io.github.clagomess.tomato.controller.main.request;

import io.github.clagomess.tomato.dto.data.RequestDto;
import io.github.clagomess.tomato.dto.tree.CollectionTreeDto;
import io.github.clagomess.tomato.dto.tree.RequestHeadDto;
import io.github.clagomess.tomato.io.repository.RequestRepository;
import io.github.clagomess.tomato.publisher.RequestPublisher;
import io.github.clagomess.tomato.publisher.key.RequestKey;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;

import static io.github.clagomess.tomato.publisher.base.EventTypeEnum.UPDATED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequestSplitPaneControllerTest {
    private final RequestPublisher requestPublisher = RequestPublisher.getInstance();
    private final RequestRepository requestRepositoryMock = Mockito.mock(RequestRepository.class);
    private final RequestSplitPaneController controller = Mockito.spy(new RequestSplitPaneController(
            requestRepositoryMock
    ));

    @BeforeEach
    void setup(){
        Mockito.reset(requestRepositoryMock);
        Mockito.reset(controller);
    }

    @Test
    void save_trigger() throws IOException {
        var triggered = new AtomicBoolean(false);
        var request = new RequestDto();
        var requestHead = new RequestHeadDto();
        requestHead.setId(request.getId());
        requestHead.setParent(new CollectionTreeDto());

        requestPublisher.getOnChange().addListener(new RequestKey(requestHead), event -> {
            triggered.set(true);
            assertEquals(UPDATED, event.getType());
        });

        controller.save(requestHead, request);

        assertTrue(triggered.get());
    }
}
