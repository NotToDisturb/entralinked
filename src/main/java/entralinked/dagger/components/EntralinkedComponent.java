package entralinked.dagger.components;

import dagger.Component;
import entralinked.Entrypoint;
import entralinked.dagger.modules.DnsServerModule;
import entralinked.dagger.modules.GameSpyModule;
import entralinked.dagger.modules.HttpModule;

import javax.inject.Singleton;

@Component(modules = {DnsServerModule.class, GameSpyModule.class, HttpModule.class})
@Singleton
public interface EntralinkedComponent {
    void inject(HttpModule httpModule);
    void inject(DnsServerModule dnsServerModule);
    void inject(GameSpyModule gameSpyModule);
    Entrypoint entrypoint();
}
