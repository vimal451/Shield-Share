package com.stackroute.filetransferservice.service;

import com.stackroute.filetransferservice.enums.RouteStatus;
import com.stackroute.filetransferservice.model.SftpRoute;
import com.stackroute.filetransferservice.repository.SftpRouteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/** Camel routes live in memory, so rebuild them from the database after a restart (they come back stopped). */
@Component
public class RouteRestorer {

    private static final Logger log = LoggerFactory.getLogger(RouteRestorer.class);

    private final SftpRouteRepository repository;
    private final FileTransferService fileTransferService;

    public RouteRestorer(SftpRouteRepository repository, FileTransferService fileTransferService) {
        this.repository = repository;
        this.fileTransferService = fileTransferService;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void restore() {
        for (SftpRoute route : repository.findAll()) {
            try {
                fileTransferService.createRoute(route);
                if (route.getStatus() != RouteStatus.INACTIVE) {
                    route.setStatus(RouteStatus.INACTIVE);
                    route.setUpdatedAt(LocalDateTime.now());
                    repository.save(route);
                }
            } catch (Exception e) {
                log.warn("Could not restore route {}: {}", route.getRouteId(), e.getMessage());
            }
        }
    }
}
