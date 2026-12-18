package io.github.clagomess.tomato.controller.main.request;

import io.github.clagomess.tomato.dto.data.EnvironmentDto;
import io.github.clagomess.tomato.dto.data.RequestDto;
import io.github.clagomess.tomato.dto.tree.RequestHeadDto;
import io.github.clagomess.tomato.io.repository.EnvironmentRepository;
import io.github.clagomess.tomato.io.repository.RequestRepository;
import io.github.clagomess.tomato.mapper.RequestMapper;
import io.github.clagomess.tomato.publisher.RequestPublisher;
import io.github.clagomess.tomato.publisher.base.PublisherEvent;
import io.github.clagomess.tomato.publisher.key.RequestKey;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.util.Optional;

import static io.github.clagomess.tomato.publisher.base.EventTypeEnum.UPDATED;

@RequiredArgsConstructor
public class RequestSplitPaneController {
    private final RequestRepository requestRepository;

    public RequestSplitPaneController() {
        this.requestRepository = new RequestRepository();
    }

    public boolean isProductionEnvironment() throws IOException {
        Optional<EnvironmentDto> current = new EnvironmentRepository()
                .getWorkspaceSessionEnvironment();

        return current.map(EnvironmentDto::isProduction)
                .orElse(false);
    }

    public void save(RequestHeadDto requestHead, RequestDto request) throws IOException {
        requestRepository.save(requestHead.getPath(), request);

        RequestMapper.INSTANCE.toRequestHead(
                requestHead,
                request
        );

        RequestPublisher.getInstance().getOnChange().publish(
                new RequestKey(requestHead),
                new PublisherEvent<>(UPDATED, requestHead)
        );
    }
}
