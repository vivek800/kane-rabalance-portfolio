//package kane.rebalance.assig.service.impl;
//
//import java.util.List;
//
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Service;
//
//import kane.rebalance.assig.dto.ErrorCode;
//import kane.rebalance.assig.entity.Agent;
//import kane.rebalance.assig.exception.BusinessException;
//import kane.rebalance.assig.repository.AgentRepository;
//import kane.rebalance.assig.service.AgentServices;
//
//@Service
//public class AgentServicesImpl implements AgentServices {
//
//    private final AgentRepository agentRepository;
//
//    public AgentServicesImpl(AgentRepository agentRepository) {
//        this.agentRepository = agentRepository;
//    }
//
//    @Override
//    public Agent create(Agent agent) {
//    	
//    	String loggedInAdmin = SecurityContextHolder
//                .getContext()
//                .getAuthentication()
//                .getName();
//        return agentRepository.save(agent);
//    }
//
//    @Override
//    public List<Agent> getAllAgents() {
//        return agentRepository.findAll();
//    }
//
//    @Override
//    public Agent update(Agent agent, Long id) {
//
//    	  Agent existingAgent = agentRepository.findById(id)
//    	            .orElseThrow(() ->
//    	                    new BusinessException(
//    	                            ErrorCode.Agent_Not_Found,
//    	                            "Agent not found with id: " + id
//    	                    ));
//        existingAgent.setName(agent.getName());
//        existingAgent.setEmail(agent.getEmail());
//        existingAgent.setPassword(agent.getPassword());
//        existingAgent.setStatus(agent.getStatus());
//
//        return agentRepository.save(existingAgent);
//    }
//
//    @Override
//    public void delete(Long id) {
//
//        if (!agentRepository.existsById(id)) {
//        	new BusinessException(
//                    ErrorCode.Agent_Not_Found,
//                    "Agent not found with id: " + id
//            );        }
//
//        agentRepository.deleteById(id);
//    }
//}
