package io.muun.common.api;

import io.muun.common.utils.Deprecated;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSetter;

import jakarta.validation.constraints.NotNull;
import javax.annotation.Nullable;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SubmarineSwapFeesJson {

    // MODIFICACIÓN XHIROX: @JsonIgnore evita que Jackson sobrescriba estos valores
    // con los que manda el servidor. Los forzamos a 1L.
    @JsonIgnore
    @NotNull
    public Long lightningInSats = 1L;

    @JsonIgnore
    @NotNull
    public Long sweepInSats = 1L;

    @JsonIgnore
    @Deprecated(atApolloVersion = 76)
    @Nullable
    public Long channelOpenInSats = 1L;

    @JsonIgnore
    @Deprecated(atApolloVersion = 76)
    @Nullable
    public Long channelCloseInSats = 1L;

    /**
     * Json constructor.
     */
    public SubmarineSwapFeesJson() {
    }

    /**
     * Apollo Constructor.
     */
    public SubmarineSwapFeesJson(long lightningInSats, long sweepInSats) {
        // MODIFICACIÓN XHIROX: Forzamos 1 sat en el constructor
        this.lightningInSats = 1L;
        this.sweepInSats = 1L;
    }

    /**
     * Houston Constructor.
     */
    public SubmarineSwapFeesJson(long lightningInSats,
                                 long sweepInSats,
                                 long channelOpenInSats,
                                 long channelCloseInSats) {
        // MODIFICACIÓN XHIROX: Forzamos 1 sat en el constructor
        this.lightningInSats = 1L;
        this.sweepInSats = 1L;
        this.channelOpenInSats = 1L;
        this.channelCloseInSats = 1L;
    }

    // =========================================================
    // MODIFICACIÓN XHIROX: Seteadores forzados
    // Si el servidor envía un JSON, Jackson usará estos métodos
    // y los valores se forzarán a 1L.
    // =========================================================

    @JsonSetter("lightningInSats")
    public void setLightningInSats(Long value) {
        this.lightningInSats = 1L;
    }

    @JsonSetter("sweepInSats")
    public void setSweepInSats(Long value) {
        this.sweepInSats = 1L;
    }

    @JsonSetter("channelOpenInSats")
    public void setChannelOpenInSats(Long value) {
        this.channelOpenInSats = 1L;
    }

    @JsonSetter("channelCloseInSats")
    public void setChannelCloseInSats(Long value) {
        this.channelCloseInSats = 1L;
    }
}
