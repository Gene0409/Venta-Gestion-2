package com.ventagestion.backend.service;

import com.ventagestion.backend.dto.venta.VentaRequest;
import com.ventagestion.backend.dto.venta.VentaResponse;
import com.ventagestion.backend.entity.Usuario;
import com.ventagestion.backend.entity.Venta;
import com.ventagestion.backend.enums.EstadoVenta;
import com.ventagestion.backend.enums.RolUsuario;
import com.ventagestion.backend.repository.UsuarioRepository;
import com.ventagestion.backend.repository.VentaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VentaServiceTest {

    @Mock private VentaRepository ventaRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private CambioVentaService cambioVentaService;

    @InjectMocks private VentaService ventaService;

    private Usuario vendedor;
    private Usuario supervisor;

    @BeforeEach
    void setUp() {
        supervisor = new Usuario();
        supervisor.setId(2L);
        supervisor.setNombres("Supervisor");
        supervisor.setApellidos("Demo");
        supervisor.setNombreUsuario("supervisor");
        supervisor.setCorreo("supervisor@test.local");
        supervisor.setPasswordHash("hash");
        supervisor.setRol(RolUsuario.SUPERVISOR);
        supervisor.setActivo(true);

        vendedor = new Usuario();
        vendedor.setId(1L);
        vendedor.setNombres("Vendedor");
        vendedor.setApellidos("Demo");
        vendedor.setNombreUsuario("vendedor");
        vendedor.setCorreo("vendedor@test.local");
        vendedor.setPasswordHash("hash");
        vendedor.setRol(RolUsuario.VENDEDOR);
        vendedor.setActivo(true);
        vendedor.setSupervisor(supervisor);
    }

    @Test
    void registrarVentaGuardaTotalYRegistraAuditoria() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(vendedor));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(invocation -> {
            Venta venta = invocation.getArgument(0);
            venta.setId(45L);
            return venta;
        });

        VentaRequest request = new VentaRequest();
        request.setClienteNombre("Cliente de prueba");
        request.setClienteContacto("+56912345678");
        request.setDescripcion("Servicio de prueba");
        request.setCodigoAutorizacion("AUT-123");
        request.setComprobanteUri("/api/archivos/prueba.jpg");
        request.setCantidad(2);
        request.setPrecioUnitario(15000L);

        VentaResponse response = ventaService.registrarVenta(1L, request);

        assertEquals(45L, response.getId());
        assertEquals(30000L, response.getMontoTotal());
        assertEquals(EstadoVenta.BORRADOR, response.getEstado());
        assertEquals(2L, response.getSupervisorId());
        verify(cambioVentaService).registrar(45L, 1L, "VENTA_CREADA", "Se registró una nueva venta.");
    }

    @Test
    void registrarVentaRechazaUsuarioQueNoEsVendedor() {
        vendedor.setRol(RolUsuario.SUPERVISOR);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(vendedor));

        VentaRequest request = new VentaRequest();
        request.setClienteNombre("Cliente");
        request.setDescripcion("Servicio");
        request.setCodigoAutorizacion("AUT-123");
        request.setComprobanteUri("/api/archivos/prueba.jpg");
        request.setCantidad(1);
        request.setPrecioUnitario(1000L);

        assertThrows(IllegalArgumentException.class,
                () -> ventaService.registrarVenta(1L, request));
        verify(ventaRepository, never()).save(any(Venta.class));
        verifyNoInteractions(cambioVentaService);
    }

    @Test
    void enviarRevisionCambiaEstadoYRegistraMovimiento() {
        Venta venta = new Venta();
        venta.setId(88L);
        venta.setVendedor(vendedor);
        venta.setSupervisor(supervisor);
        venta.setClienteNombre("Cliente");
        venta.setDescripcion("Servicio");
        venta.setCodigoAutorizacion("AUT-88");
        venta.setComprobanteUri("/api/archivos/88.jpg");
        venta.setCantidad(1);
        venta.setPrecioUnitario(9900L);
        venta.setMontoTotal(9900L);
        venta.setEstado(EstadoVenta.BORRADOR);

        when(ventaRepository.findById(88L)).thenReturn(Optional.of(venta));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        VentaResponse response = ventaService.enviarRevision(88L, 1L);

        assertEquals(EstadoVenta.ENVIADA, response.getEstado());
        assertNotNull(response.getFechaEnvio());
        verify(cambioVentaService).registrar(88L, 1L, "VENTA_ENVIADA", "La venta fue enviada a revisión.");
    }
}
