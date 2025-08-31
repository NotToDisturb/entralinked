package entralinked.network.gamespy;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import entralinked.model.user.UserManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.introspect.AnnotatedClass;
import com.fasterxml.jackson.databind.introspect.AnnotatedClassResolver;
import com.fasterxml.jackson.databind.jsontype.NamedType;

import entralinked.Entralinked;
import entralinked.network.NettyServerBase;
import entralinked.network.gamespy.request.GameSpyRequest;
import entralinked.serialization.GameSpyMessageFactory;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.epoll.EpollServerSocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.DelimiterBasedFrameDecoder;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.util.concurrent.DefaultEventExecutor;
import io.netty.util.concurrent.EventExecutorGroup;

import javax.inject.Inject;


public class GameSpyServer extends NettyServerBase {
    private final ObjectMapper mapper;
    private final Map<String, Class<GameSpyRequest>> requestTypes;
    private final EventExecutorGroup handlerGroup = new DefaultEventExecutor(threadFactory);
    private final UserManager userManager;

    @Inject
    public GameSpyServer(ObjectMapper mapper, UserManager userManager, Map<String, Class<GameSpyRequest>> requestTypes) {
        super("GameSpy", 29900);
        this.mapper = mapper;
        this.userManager = userManager;
        this.requestTypes = requestTypes;
    }
    
    @Override
    public ChannelFuture bootstrap(int port) {
        return new ServerBootstrap()
                .group(eventLoopGroup)
                .channel(usingEpoll ? EpollServerSocketChannel.class : NioServerSocketChannel.class)
                .childHandler(new ChannelInitializer<>() {
                    @Override
                    protected void initChannel(Channel channel) {
                        ChannelPipeline pipeline = channel.pipeline();
                        pipeline.addLast(new ReadTimeoutHandler(180));
                        pipeline.addLast(new DelimiterBasedFrameDecoder(512, Unpooled.wrappedBuffer("\\final\\".getBytes())));
                        pipeline.addLast(new GameSpyRequestDecoder(mapper, requestTypes));
                        pipeline.addLast(new GameSpyMessageEncoder(mapper));
                        pipeline.addLast(handlerGroup, new GameSpyHandler(userManager));
                    }
                }).bind(port).awaitUninterruptibly();
    }
}
