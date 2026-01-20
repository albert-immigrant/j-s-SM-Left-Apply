package com.leave.config;

import com.leave.model.LeaveStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.persist.DefaultStateMachinePersister;
import org.springframework.statemachine.persist.StateMachinePersister;

@Configuration
public class StateMachinePersistConfig {

    @Bean
    public StateMachinePersister<LeaveStatus, String, String> stateMachinePersister() {
        // In-memory persister for simplicity
        // In production, you might want to use Redis or database-based persister
        return new DefaultStateMachinePersister<>(new InMemoryStateMachinePersist<>());
    }

    // Simple in-memory persister implementation
    private static class InMemoryStateMachinePersist<S, E> 
            implements org.springframework.statemachine.persist.StateMachinePersist<S, E, String> {
        
        private final java.util.Map<String, org.springframework.statemachine.state.StateMachineContext<S, E>> contexts = 
                new java.util.concurrent.ConcurrentHashMap<>();

        @Override
        public void write(org.springframework.statemachine.state.StateMachineContext<S, E> context, String contextObj) throws Exception {
            contexts.put(contextObj, context);
        }

        @Override
        public org.springframework.statemachine.state.StateMachineContext<S, E> read(String contextObj) throws Exception {
            return contexts.get(contextObj);
        }
    }
}
