package com.stackroute.filetransferservice.service;

import com.stackroute.filetransferservice.enums.RouteStatus;
import com.stackroute.filetransferservice.model.SftpRoute;
import com.stackroute.filetransferservice.repository.SftpRouteRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RouteRestorerTest {

    @Test
    void rebuildsEveryStoredRouteAndMarksItInactive() throws Exception {
        SftpRouteRepository repo = mock(SftpRouteRepository.class);
        FileTransferService transfers = mock(FileTransferService.class);
        SftpRoute active = new SftpRoute();
        active.setRouteId("a");
        active.setStatus(RouteStatus.ACTIVE);
        SftpRoute broken = new SftpRoute();
        broken.setRouteId("b");
        broken.setStatus(RouteStatus.INACTIVE);
        when(repo.findAll()).thenReturn(List.of(active, broken));
        doThrow(new RuntimeException("bad route")).when(transfers).createRoute(broken);

        new RouteRestorer(repo, transfers).restore();   // one broken route must not stop the others

        verify(transfers).createRoute(active);
        verify(transfers).createRoute(broken);
        assertEquals(RouteStatus.INACTIVE, active.getStatus());
        verify(repo).save(active);
    }
}
