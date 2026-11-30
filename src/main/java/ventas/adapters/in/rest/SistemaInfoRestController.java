package ventas.adapters.in.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import ventas.adapters.in.rest.dto.VersionResponseDto;

@RestController
public class SistemaInfoRestController {

    private static final String ARTEFACTO = "ventas-tcsw";
    private static final String VERSION = "1.0.0";
    private static final String ESTADO = "UP";

    @GetMapping("/version")
    public ResponseEntity<VersionResponseDto> obtenerVersion() {
        return ResponseEntity.ok(new VersionResponseDto(ARTEFACTO, VERSION, ESTADO));
    }
}
