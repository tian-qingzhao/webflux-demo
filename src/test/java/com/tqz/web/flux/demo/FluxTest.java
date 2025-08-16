package com.tqz.web.flux.demo;

import org.junit.Test;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * <p>测试flux的基本api使用
 *
 * @author tianqingzhao
 * @since 2023/3/8 10:11
 */
public class FluxTest {

    @Test
    public void testFlux() {
        Flux<String> flux = Flux.just("beijing", "shanghai", "guangzhou").map(item -> {
            if ("shanghai1".equals(item)) {
                throw new RuntimeException("故意抛出异常.");
            }
            return item;
        });
        flux.subscribe(System.out::println,
                error -> System.out.println(error.getMessage()),
                () -> System.out.println("Done."));
    }

    @Test
    public void testFlatMap() {
        System.out.println("============flatMap============");
        Flux<Entry> flatMapFlux = Flux.just(
                new Entry(1, Arrays.asList("a", "b", "c")),
                new Entry(2, Arrays.asList("c", "d", "e")),
                new Entry(3, Arrays.asList("f", "g")));
        flatMapFlux.flatMap(item -> Flux.fromStream(item.tags.stream())).subscribe(System.out::println);
    }

    @Test
    public void testFilter() {
        System.out.println("============filter============");
        Flux<String> filterFlux = Flux.just("zhangsan", "lisi", "wangwu");
        // 元素包含 z 的才输出，符合预期的只有 zhangsan
        filterFlux.filter(item -> item.contains("z")).subscribe(System.out::println);
    }

    @Test
    public void testTake() {
        System.out.println("============take/takeLast/takeUntil/elementAt============");
        Flux<String> takeFlux = Flux.just("a", "b", "c", "d", "e", "f");
        // take表示取几个，takeLast表示取最后几个，takeUntil表示截止到哪里，elementAt表示取索引第几个的元素
        takeFlux.take(5).takeLast(3).takeUntil("d"::equalsIgnoreCase).elementAt(1).subscribe(System.out::println);

        Flux<String> takeWhileFlux = Flux.just("a", "b", "c", "d", "e", "f");
        takeWhileFlux.takeWhile("c"::equals).subscribe(System.out::println);
    }

    @Test
    public void testCollect() {
        System.out.println("============collectList/collectSortedList============");

        Flux<Integer> collectFlux = Flux.just(1, 5, 2, 7, 3);
        // 集合
        collectFlux.collectList().subscribe(System.out::println);
        // 排序
        collectFlux.collectSortedList().subscribe(System.out::println);
        // 倒序排序
        collectFlux.collectSortedList(Comparator.reverseOrder()).subscribe(System.out::println);
    }

    @Test
    public void testConcat() throws InterruptedException {
        System.out.println("============concat============");

        // concatFlux1取每个元素的时候延迟1秒，注意：是每个元素都会延迟1秒。
        Flux<Integer> concatFlux1 = Flux.just(1, 2, 3, 4, 5).delayElements(Duration.ofSeconds(1));
        Flux<Integer> concatFlux2 = Flux.just(10, 20, 30, 40, 50);
        Flux<Integer> concatFlux3 = Flux.just(100, 200, 300, 400, 500);

        // concat的操作是当concatFlux1消费完的时候，才会消费concatFlux2、concatFlux3
        Flux.concat(concatFlux1, concatFlux2, concatFlux3).subscribe(System.out::println);

        TimeUnit.SECONDS.sleep(1000);
    }

    @Test
    public void testMerge() throws InterruptedException {
        System.out.println("============merge============");

        // concatFlux1取每个元素的时候延迟1秒，注意：是每个元素都会延迟1秒。
        Flux<Integer> concatFlux1 = Flux.just(1, 2, 3, 4, 5).delayElements(Duration.ofSeconds(1));
        Flux<Integer> concatFlux2 = Flux.just(10, 20, 30, 40, 50);
        Flux<Integer> concatFlux3 = Flux.just(100, 200, 300, 400, 500);

        // merge的操作是有元素就消费
        Flux.merge(concatFlux1, concatFlux2, concatFlux3).subscribe(System.out::println);

        System.out.println("=============");
        Flux.merge(
                        Flux.interval(Duration.ofMillis(0), Duration.ofMillis(100)).take(5),
                        Flux.interval(Duration.ofMillis(50), Duration.ofMillis(100)).take(5))
                .toStream()
                .forEach(System.out::println);

        Flux.mergeSequential(
                        Flux.interval(Duration.ofMillis(0), Duration.ofMillis(100)).take(5),
                        Flux.interval(Duration.ofMillis(50), Duration.ofMillis(100)).take(5))
                .toStream()
                .forEach(System.out::println);

        TimeUnit.SECONDS.sleep(1000);
    }

    @Test
    public void testDistinct() {
        Flux<Integer> flux = Flux.just(1, 2, 5, 1, 1, 3, 5, 6, 3);
        // 所有的元素进行去重
        flux.distinct().subscribe(System.out::print);

        System.out.println();

        // 紧邻的去重
        flux.distinctUntilChanged().subscribe(System.out::print);

        System.out.println();
    }

    @Test
    public void testBuffer() {
        // 每次调用onNext获取buffer指定的数量
        Flux.range(1, 51).buffer(5).subscribe(System.out::println);
    }

    @Test
    public void testIgnoreElements() {
        // 忽略元素
        Flux.range(0, 10).ignoreElements().subscribe(System.out::println);
    }

    @Test
    public void testReduce() {
        // 累计的计算
        Flux.just(1, 2, 3, 4, 5).reduce(0, Integer::sum).subscribe(System.out::println);
    }

    @Test
    public void testInterval() throws InterruptedException {
        //  创建一个包含了从0开始递增的Long对象的序列。其中包含的元素按照指定的间隔来发布。
        //  除了间隔时间之外，还可以指定起始元素发布之前的延迟时间
        Flux.interval(Duration.ofSeconds(2)).subscribe(System.out::println);
        // 第一个参数为每次延迟多久，第二个参数为多久执行一次
        Flux.interval(Duration.ofSeconds(2), Duration.ofSeconds(10)).subscribe(System.out::println);

        TimeUnit.SECONDS.sleep(1000);
    }

    @Test
    public void testRange() {
        // 从哪里开始，生成多少个元素
        Flux.range(50, 100).subscribe(System.out::println);
    }

    @Test
    public void testScheduler() {
        Flux.create(sink -> {
                    sink.next(Thread.currentThread().getName());
                    sink.complete();
                }).publishOn(Schedulers.single())
                .map(x -> String.format("[%s] %s", Thread.currentThread().getName(), x))
                .publishOn(Schedulers.boundedElastic())
                .map(x -> String.format("[%s] %s", Thread.currentThread().getName(), x))
                .subscribeOn(Schedulers.parallel())
                .toStream()
                .forEach(System.out::println);
    }

    public static class Entry {

        private Integer id;

        private List<String> tags;

        public Entry(Integer id, List<String> tags) {
            this.id = id;
            this.tags = tags;
        }
    }
}
