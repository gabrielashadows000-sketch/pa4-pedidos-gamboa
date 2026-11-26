package com.isil.edu.pe.spedidos.controller;

import com.isil.edu.pe.spedidos.client.PedidoReporteClient;
import com.isil.edu.pe.spedidos.client.ReportesClientException;
import com.isil.edu.pe.spedidos.client.ReportesNoDisponibleException;
import com.isil.edu.pe.spedidos.exception.PedidoException;
import com.isil.edu.pe.spedidos.service.PedidoRevisionService;
import com.isil.edu.pe.spedidos.service.domain.RevisionPedido;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * PA4 - Vista MVC/JSP de supervisión de pedidos.
 *
 * <p>Flujos:</p>
 * <pre>
 * GET  /supervision/pedidos            -> PedidoReporteClient -> HTTP -> pedidos-reportes-service
 * POST /supervision/pedidos/{id}/revisar -> PedidoRevisionService -> Repository JDBC -> MySQL
 * </pre>
 *
 * <p>Este Controller no contiene SQL ni lógica de negocio: recibe parámetros, delega y construye el
 * {@link Model}. El POST aplica Post/Redirect/Get; CSRF y roles los controla Spring Security.</p>
 */
@Controller
@RequestMapping("/supervision/pedidos")
public class PedidoSupervisionController {

  private static final Logger log = LoggerFactory.getLogger(PedidoSupervisionController.class);

  private static final String VISTA = "supervision-pedidos";
  private static final String REDIRECT = "redirect:/supervision/pedidos";

  private final PedidoRevisionService revisionService;
  private final PedidoReporteClient reporteClient;

  public PedidoSupervisionController(PedidoRevisionService revisionService,
      PedidoReporteClient reporteClient) {
    this.revisionService = revisionService;
    this.reporteClient = reporteClient;
  }

  @GetMapping
  public String supervisar(
      @RequestParam(required = false) String estado,
      Authentication authentication,
      Model model,
      HttpServletResponse response) {

    model.addAttribute("estadoSeleccionado", estado);
    model.addAttribute("puedeRevisar", esOperador(authentication));
    model.addAttribute("revisiones", List.of());

    try {
      model.addAttribute("revisiones", reporteClient.listarRevisiones(estado));
      model.addAttribute("estadisticas", reporteClient.obtenerEstadisticas());
    } catch (ReportesNoDisponibleException e) {
      // Se registra la causa técnica en el log; al usuario solo le llega un mensaje comprensible.
      log.warn("pedidos-reportes-service no disponible: {}", e.getCause() != null
          ? e.getCause().getMessage() : e.getMessage());
      response.setStatus(HttpStatus.SERVICE_UNAVAILABLE.value());
      model.addAttribute("errorServicio", e.getMessage());
    } catch (ReportesClientException e) {
      response.setStatus(e.getStatus());
      model.addAttribute("errorServicio", e.getMessage());
    }

    return VISTA;
  }

  @PostMapping("/{id}/revisar")
  public String revisar(
      @PathVariable String id,
      @RequestParam(required = false) String observacion,
      RedirectAttributes redirectAttributes) {

    try {
      Long pedidoId = Long.valueOf(id.trim());
      RevisionPedido revision = revisionService.revisarPedido(pedidoId, observacion);
      redirectAttributes.addFlashAttribute("exito",
          "Pedido #" + revision.pedidoId() + " revisado correctamente.");
    } catch (NumberFormatException e) {
      redirectAttributes.addFlashAttribute("error", "El identificador del pedido no es válido.");
    } catch (PedidoException e) {
      // Validación, pedido inexistente o ya revisado: mensaje de negocio, sin cambios parciales.
      redirectAttributes.addFlashAttribute("error", e.getMessage());
    } catch (RuntimeException e) {
      log.error("Error inesperado al revisar el pedido {}.", id, e);
      redirectAttributes.addFlashAttribute("error",
          "Ocurrió un error interno al revisar el pedido. No se realizaron cambios.");
    }

    // PRG: nunca se renderiza la vista desde el POST.
    return REDIRECT;
  }

  private boolean esOperador(Authentication authentication) {
    return authentication != null && authentication.getAuthorities().stream()
        .anyMatch(a -> "ROLE_OPERADOR".equals(a.getAuthority()));
  }
}
