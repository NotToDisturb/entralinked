package entralinked;

import java.lang.reflect.InvocationTargetException;
import java.net.InetAddress;

import javax.inject.Inject;
import javax.swing.SwingUtilities;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import entralinked.gui.view.MainView;
import entralinked.model.dlc.DlcList;
import entralinked.model.player.PlayerManager;
import entralinked.model.user.UserManager;
import entralinked.network.dns.DnsServer;
import entralinked.network.gamespy.GameSpyServer;
import entralinked.network.http.HttpServer;

@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Entralinked {
    @Getter
    private final Configuration configuration;
    @Getter
    private final DlcList dlcList;
    @Getter
    private final UserManager userManager;
    @Getter
    private final PlayerManager playerManager;
    private final InetAddress inetAddress;
    private final DnsServer dnsServer;
    private final GameSpyServer gameSpyServer;
    private final HttpServer httpServer;
    private MainView mainView;
    @Getter
    private boolean initialized;

    public void start(String[] args) {
        long beginTime = System.currentTimeMillis();
        
        // Read command line arguments
        CommandLineArguments arguments = new CommandLineArguments(args);
        
        // Create GUI if enabled
        if(!arguments.disableGui()) {
            try {
                SwingUtilities.invokeAndWait(() -> mainView = new MainView(this));
            } catch (InvocationTargetException | InterruptedException e) {
                log.error("An error occured whilst creating main view", e);
            }
        }
        
        // Log premain errors
        if(!LauncherAgent.isBouncyCastlePresent()) {
            log.error("Could not add BouncyCastle to SystemClassLoader search", LauncherAgent.getCause());
        }
        
        // Start servers
        boolean started = startServers();
        
        // Post-startup
        if(started) {
            String hostIpAddress = inetAddress.getHostAddress();
            log.info("Startup complete! Took a total of {} milliseconds", System.currentTimeMillis() - beginTime);
            log.info("Configure your DS to use the following DNS server: {}", hostIpAddress);
            
            if(mainView != null) {
                SwingUtilities.invokeLater(() -> {
                    mainView.setStatusLabelText("Configure your DS to use the following DNS server: %s".formatted(hostIpAddress));
                });
            }
        } else {
            stopServers();
            
            if(mainView != null) {
                SwingUtilities.invokeLater(() -> mainView.setStatusLabelText(
                        "ERROR: Entralinked failed to start. Please check the logs for info."));
            }
        }
        
        initialized = true;
    }
    
    public boolean startServers() {
        log.info("Starting servers ...");
        return httpServer.start() && gameSpyServer.start() && dnsServer.start();
    }
    
    public void stopServers() {
        log.info("Stopping servers ...");
        httpServer.stop();
        gameSpyServer.stop();
        dnsServer.stop();
    }
}
