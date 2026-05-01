package com.finflow.user.service.impl;
import com.finflow.user.domain.base.HistoryEntity;
import com.finflow.user.service.HistoryService;
import com.finflow.user.repository.HistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Log4j2
@Service
@RequiredArgsConstructor
public class HistoryServiceImpl implements HistoryService {
    private final HistoryRepository repository;

    @Override
    @Transactional
    public HistoryEntity create(HistoryEntity entity) {
        log.debug("Request -- create history data: {}", entity);

        repository.save(entity);

        log.debug("Response -- history data: {}", entity);
        return entity;
    }
}
