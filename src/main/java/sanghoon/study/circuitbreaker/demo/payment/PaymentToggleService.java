package sanghoon.study.circuitbreaker.demo.payment;

import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.stereotype.Service;

@Service
public class PaymentToggleService {

    private final AtomicBoolean enabled = new AtomicBoolean(true);

    public boolean isEnabled() {
        return enabled.get();
    }

    public boolean change(boolean enabled) {
        this.enabled.set(enabled);
        return this.enabled.get();
    }
}