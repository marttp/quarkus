package io.quarkus.data.hibernate.deployment.test;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import io.quarkus.hibernate.reactive.panache.common.WithTransaction;
import io.quarkus.test.QuarkusExtensionTest;
import io.quarkus.test.vertx.RunOnVertxContext;
import io.quarkus.test.vertx.UniAsserter;
import io.smallrye.mutiny.Uni;

public class ReactiveOnlyTest {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            .withApplicationRoot((jar) -> jar
                    .addAsResource("application-reactive-only.properties", "application.properties")
                    .addClasses(MyReactiveEntity.class, MyReactiveEntity_.class, _MyReactiveEntity.class,
                            _MyReactiveEntity._ManagedReactiveQueries.class));

    @WithTransaction
    Uni<Void> persistManaged() {
        MyReactiveEntity entity = new MyReactiveEntity();
        entity.foo = "managed";
        return entity.persist().replaceWithVoid();
    }

    @WithTransaction(stateless = true)
    Uni<Long> countStateless() {
        return MyReactiveEntity_.recordReactive().count();
    }

    @WithTransaction
    Uni<Long> deleteAll() {
        return MyReactiveEntity_.managedReactive().deleteAll();
    }

    @RunOnVertxContext
    @Test
    void testRepositoriesWithoutBlockingPersistenceUnit(UniAsserter asserter) {
        asserter.execute(() -> deleteAll());
        asserter.execute(() -> persistManaged());
        asserter.assertThat(() -> countStateless(), count -> assertThat(count).isEqualTo(1L));
        asserter.execute(() -> deleteAll());
    }
}
