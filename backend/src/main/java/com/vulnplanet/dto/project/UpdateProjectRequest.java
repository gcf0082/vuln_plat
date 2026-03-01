package com.vulnplanet.dto.project;

import jakarta.validation.constraints.Size;
import java.util.List;

public class UpdateProjectRequest {
    
    @Size(max = 200, message = "项目名称最多 200 个字符")
    private String name;
    
    @Size(max = 5000, message = "项目描述最多 5000 个字符")
    private String description;
    
    @Size(max = 500, message = "Logo URL 最多 500 个字符")
    private String logoUrl;
    
    private Boolean active;
    
    private List<ScopeRequest> scopes;
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLogoUrl() { return logoUrl; }
    public void setLogoUrl(String logoUrl) { this.logoUrl = logoUrl; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
    public List<ScopeRequest> getScopes() { return scopes; }
    public void setScopes(List<ScopeRequest> scopes) { this.scopes = scopes; }
    
    public static class ScopeRequest {
        @Size(max = 500, message = "目标最多 500 个字符")
        private String target;
        
        @Size(max = 20, message = "类型最多 20 个字符")
        private String type;
        
        @Size(max = 200, message = "备注最多 200 个字符")
        private String remark;
        
        public String getTarget() { return target; }
        public void setTarget(String target) { this.target = target; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getRemark() { return remark; }
        public void setRemark(String remark) { this.remark = remark; }
    }
}
