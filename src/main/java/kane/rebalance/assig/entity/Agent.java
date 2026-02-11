//package kane.rebalance.assig.entity;
//
//import jakarta.persistence.Column;
//import kane.rebalance.assig.enums.AgentStatus;
//
//public class Agent {
//
//    private long id;
//    private String name;
//    private String email;
//    private String password;
//    private AgentStatus status;
//
//    
//    public Agent() {}
//
//    public Agent(long id, String name, String email, String password, AgentStatus status) {
//        this.id = id;
//        this.name = name;
//        this.email = email;
//        this.password = password;
//        this.status = status;
//    }
//
//    
//    public long getId() {
//        return id;
//    }
//
//    public void setId(long id) {
//        this.id = id;
//    }
//    @Column(name = "created_by", nullable = false)
//    private Long createdById; 
//    
//    public Long getCreatedById() {
//		return createdById;
//	}
//
//	public void setCreatedById(Long createdById) {
//		this.createdById = createdById;
//	}
//
//	public String getName() {
//        return name;
//    }
//
//    public void setName(String name) {
//        this.name = name;
//    }
//
//    public String getEmail() {
//        return email;
//    }
//
//    public void setEmail(String email) {
//        this.email = email;
//    }
//
//    public String getPassword() {
//        return password;
//    }
//
//    public void setPassword(String password) {
//        this.password = password;
//    }
//
//    public AgentStatus getStatus() {
//        return status;
//    }
//
//    public void setStatus(AgentStatus status) {
//        this.status = status;
//    }
//}
