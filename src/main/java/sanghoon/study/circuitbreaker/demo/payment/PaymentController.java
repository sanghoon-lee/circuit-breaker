package sanghoon.study.circuitbreaker.demo.payment;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentToggleService paymentToggleService;

    public PaymentController(PaymentToggleService paymentToggleService) {
        this.paymentToggleService = paymentToggleService;
    }

    @PostMapping("/toggle")
    public Map<String, Object> toggle(@RequestParam boolean enabled) {
        boolean current = paymentToggleService.change(enabled);
        return Map.of(
                "paymentEnabled", current,
                "changedAt", LocalDateTime.now().toString()
        );
    }

    @GetMapping("/status")
    public Map<String, Object> status() {
        return Map.of(
                "paymentEnabled", paymentToggleService.isEnabled()
        );
    }

    @PostMapping("/process/{orderId}")
    public Map<String, Object> process(@PathVariable String orderId) {
        if (!paymentToggleService.isEnabled()) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Payment service is unavailable"
            );
        }

        return Map.of(
                "success", true,
                "orderId", orderId,
                "message", "Payment completed",
                "processedAt", LocalDateTime.now().toString()
        );
    }
}