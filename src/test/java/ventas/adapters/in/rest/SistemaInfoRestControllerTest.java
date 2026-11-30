package ventas.adapters.in.rest;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ventas.adapters.in.rest.dto.VersionResponseDto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class SistemaInfoRestControllerTest {

    @Test
    void obtenerVersionDevuelveMetadatosDeLiberacionV1() {
        SistemaInfoRestController controller = new SistemaInfoRestController();
        ResponseEntity<VersionResponseDto> response = controller.obtenerVersion();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("ventas-tcsw", response.getBody().getArtefacto());
        assertEquals("1.0.0", response.getBody().getVersion());
        assertEquals("UP", response.getBody().getEstado());

        VersionResponseDto dto = new VersionResponseDto();
        dto.setArtefacto("ventas-tcsw");
        dto.setVersion("1.0.0");
        dto.setEstado("UP");
        assertEquals("1.0.0", dto.getVersion());
    }
}
