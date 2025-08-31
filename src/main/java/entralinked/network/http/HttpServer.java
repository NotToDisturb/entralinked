package entralinked.network.http;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import io.javalin.Javalin;
import io.javalin.util.JavalinException;

import javax.inject.Inject;

@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class HttpServer {
    private final Javalin javalin;
    private boolean started;
    
    public boolean start() {
        if(started) {
            return true;
        }
        
        log.info("Starting HTTP server ...");
        
        try {
            javalin.start();
        } catch(JavalinException e) {
            log.error("Could not start HTTP server", e);
            return false;
        }
        
        started = true;
        return true;
    }
    
    public boolean stop() {
        if(!started) {
            return true;
        }
        
        log.info("Stopping HTTP server ...");
        
        try {
            javalin.stop();
        } catch(JavalinException e) {
            log.error("Could not stop HTTP server", e);
            return false;
        }
        
        started = false;
        return true;
    }
}
