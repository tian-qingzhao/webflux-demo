package com.tqz.web.flux.demo;

import org.junit.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * <p>测试 {@link Mono}
 *
 * @author tianqingzhao
 * @since 2023/3/12 19:41
 */
public class MonoTest {

    @Test
    public void testMono() {
        Mono<String> mono = Mono.just("beijing");
        mono.subscribe(System.out::println,
                error -> System.out.println(error.getMessage()),
                () -> System.out.println("Done"));

        System.out.println("============map============");
        Flux<String> mapFlux = Flux.just("beijing", "shanghai", "guangzhou");
        mapFlux.map(String::length).subscribe(System.out::println);
    }
}
