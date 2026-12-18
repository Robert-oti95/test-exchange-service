
package pe.test.exchange.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "conversions")
public class ConversionJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal monto;

    @Column(name = "moneda_origen", nullable = false, length = 3)
    private String monedaOrigen;

    @Column(name = "moneda_destino", nullable = false, length = 3)
    private String monedaDestino;

    @Column(name = "tipo_cambio", nullable = false, precision = 19, scale = 8)
    private BigDecimal tipoCambio;

    @Column(name = "monto_convertido", nullable = false, precision = 19, scale = 2)
    private BigDecimal montoConvertido;

    @Column(name = "fecha_operacion", nullable = false)
    private LocalDateTime fechaOperacion;

    protected ConversionJpaEntity() {
    }

    public ConversionJpaEntity(
            BigDecimal monto,
            String monedaOrigen,
            String monedaDestino,
            BigDecimal tipoCambio,
            BigDecimal montoConvertido,
            LocalDateTime fechaOperacion
    ) {
        this.monto = monto;
        this.monedaOrigen = monedaOrigen;
        this.monedaDestino = monedaDestino;
        this.tipoCambio = tipoCambio;
        this.montoConvertido = montoConvertido;
        this.fechaOperacion = fechaOperacion;
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public String getMonedaOrigen() {
        return monedaOrigen;
    }

    public String getMonedaDestino() {
        return monedaDestino;
    }

    public BigDecimal getTipoCambio() {
        return tipoCambio;
    }

    public BigDecimal getMontoConvertido() {
        return montoConvertido;
    }

    public LocalDateTime getFechaOperacion() {
        return fechaOperacion;
    }
}
