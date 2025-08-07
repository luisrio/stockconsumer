package com.example.stockconsumer.service;

import com.example.stockconsumer.stock.Product;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import org.springframework.stereotype.Service;

@Service
public class ProductFilterService {

    // Replace these with real async checks if needed (HTTP/DB calls returning Mono<Boolean>)
    private Mono<Boolean> passesEan(String ean) {
        return Mono.just(ean != null && !ean.isBlank() && ean.startsWith("123"));
    }
    private Mono<Boolean> passesNational(String nat) {
        return Mono.just(nat != null && nat.length() == 8);
    }
    private Mono<Boolean> passesDescription(String d) {
        return Mono.just(d != null && d.toLowerCase().contains("widget"));
    }

    /** Returns a label ("EAN", "NATIONAL", "DESCRIPTION") or empty if none pass. */
    public Mono<String> validateSequential(Product p) {
        Mono<String> ean = passesEan(p.eanCode()).filter(Boolean::booleanValue).map(__ -> "EAN");
        Mono<String> nat = passesNational(p.nationalCode()).filter(Boolean::booleanValue).map(__ -> "NATIONAL");
        Mono<String> des = passesDescription(p.description()).filter(Boolean::booleanValue).map(__ -> "DESCRIPTION");
        return Flux.concat(ean, nat, des).next();
    }
}
