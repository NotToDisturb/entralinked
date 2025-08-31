package entralinked;

import entralinked.dagger.components.DaggerEntralinkedComponent;
import entralinked.dagger.components.EntralinkedComponent;
import entralinked.dagger.modules.DnsServerModule;
import entralinked.dagger.modules.GameSpyModule;
import entralinked.dagger.modules.HttpModule;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;

@Slf4j
@AllArgsConstructor(onConstructor_ = @Inject)
public class Entrypoint {

    private Entralinked entralinked;

    public static void main(String[] args) {
        log.info("Initializing dependency injection...");
        EntralinkedComponent component = DaggerEntralinkedComponent.create();
        component.inject(new DnsServerModule());
        component.inject(new GameSpyModule());
        component.inject(new HttpModule());

        log.info("Starting Entralinked...");
        component.entrypoint().startEntralinked(args);
    }

    public void startEntralinked(String[] args) {
        entralinked.start(args);
    }
}
