package ventas.adapters.in.rest.dto;

public class VersionResponseDto {

    private String artefacto;
    private String version;
    private String estado;

    public VersionResponseDto() {
    }

    public VersionResponseDto(String artefacto, String version, String estado) {
        this.artefacto = artefacto;
        this.version = version;
        this.estado = estado;
    }

    public String getArtefacto() {
        return artefacto;
    }

    public void setArtefacto(String artefacto) {
        this.artefacto = artefacto;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
