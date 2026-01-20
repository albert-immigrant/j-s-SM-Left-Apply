package com.leave.service;

import com.leave.model.LeaveStatus;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.StateMachineBuilder;
import org.springframework.statemachine.state.DefaultStateMachineContext;
import org.springframework.statemachine.state.StateMachineContext;
import org.springframework.stereotype.Service;

import java.util.EnumSet;

@Service
public class StateMachineService {

    private StateMachineBuilder.Builder<LeaveStatus, String> createBuilder() throws Exception {
        StateMachineBuilder.Builder<LeaveStatus, String> builder = StateMachineBuilder.builder();

        builder.configureConfiguration()
            .withConfiguration()
            .autoStartup(false);

        builder.configureStates()
            .withStates()
            .initial(LeaveStatus.APPLIED)
            .states(EnumSet.allOf(LeaveStatus.class))
            .end(LeaveStatus.APPROVED)
            .end(LeaveStatus.REJECTED)
            .end(LeaveStatus.CANCELLED);

        builder.configureTransitions()
            // User applies -> L1 pending
            .withExternal()
                .source(LeaveStatus.APPLIED)
                .target(LeaveStatus.L1_PENDING)
                .event("SUBMIT")
            .and()
            // User cancels from any state
            .withExternal()
                .source(LeaveStatus.APPLIED)
                .target(LeaveStatus.CANCELLED)
                .event("CANCEL")
            .and()
            .withExternal()
                .source(LeaveStatus.L1_PENDING)
                .target(LeaveStatus.CANCELLED)
                .event("CANCEL")
            .and()
            // L1 actions
            .withExternal()
                .source(LeaveStatus.L1_PENDING)
                .target(LeaveStatus.L2_PENDING)
                .event("L1_PASS")
            .and()
            .withExternal()
                .source(LeaveStatus.L1_PENDING)
                .target(LeaveStatus.REJECTED)
                .event("L1_REJECT")
            .and()
            .withExternal()
                .source(LeaveStatus.L1_PENDING)
                .target(LeaveStatus.RETURNED_TO_USER)
                .event("L1_RETURN")
            .and()
            // User resubmits after return
            .withExternal()
                .source(LeaveStatus.RETURNED_TO_USER)
                .target(LeaveStatus.L1_PENDING)
                .event("RESUBMIT")
            .and()
            // L2 actions
            .withExternal()
                .source(LeaveStatus.L2_PENDING)
                .target(LeaveStatus.APPROVED)
                .event("L2_PASS")
            .and()
            .withExternal()
                .source(LeaveStatus.L2_PENDING)
                .target(LeaveStatus.REJECTED)
                .event("L2_REJECT")
            .and()
            .withExternal()
                .source(LeaveStatus.L2_PENDING)
                .target(LeaveStatus.RETURNED_TO_L1)
                .event("L2_RETURN")
            .and()
            // L1 resubmits after L2 return
            .withExternal()
                .source(LeaveStatus.RETURNED_TO_L1)
                .target(LeaveStatus.L2_PENDING)
                .event("L1_RESUBMIT");

        return builder;
    }

    public StateMachine<LeaveStatus, String> createStateMachine() throws Exception {
        return createBuilder().build();
    }

    public StateMachine<LeaveStatus, String> createStateMachineWithState(LeaveStatus initialState) throws Exception {
        StateMachine<LeaveStatus, String> stateMachine = createBuilder().build();
        stateMachine.getStateMachineAccessor()
                .doWithAllRegions(access -> {
                    StateMachineContext<LeaveStatus, String> context = new DefaultStateMachineContext<>(
                            initialState, null, null, null);
                    access.resetStateMachine(context);
                });
        return stateMachine;
    }
}
