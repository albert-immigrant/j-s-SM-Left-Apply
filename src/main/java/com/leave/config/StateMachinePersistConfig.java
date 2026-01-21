package com.leave.config;

import com.leave.model.LeaveStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.StateMachineContext;
import org.springframework.statemachine.StateMachinePersist;
import org.springframework.statemachine.persist.DefaultStateMachinePersister;
import org.springframework.statemachine.persist.StateMachinePersister;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
public class StateMachinePersistConfig {

    @Bean
    public StateMachinePersister<LeaveStatus, String, String> stateMachinePersister() {
        return new DefaultStateMachinePersister<>(new InMemoryStateMachinePersist<>());
    }

    /**
     * Simple in-memory StateMachinePersist implementation for Spring Statemachine 4.0.
     */
    private static class InMemoryStateMachinePersist<S, E> implements StateMachinePersist<S, E, String> {
        
        private final Map<String, StateMachineContext<S, E>> store = new ConcurrentHashMap<>();

        @Override
        public void write(StateMachineContext<S, E> context, String contextObj) throws Exception {
            store.put(contextObj, context);
        }

        @Override
        public StateMachineContext<S, E> read(String contextObj) throws Exception {
            return store.get(contextObj);
        }
    }
}
