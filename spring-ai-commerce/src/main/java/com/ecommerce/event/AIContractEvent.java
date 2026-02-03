package com.ecommerce.event;

import org.springframework.context.ApplicationEvent;

public class AIContractEvent extends ApplicationEvent {
    private String type;
    private String contractId;
    private String terms;
    private String contractType;

    public AIContractEvent(Object source, String type) {
        super(source);
        this.type = type;
    }

    public AIContractEvent(Object source, String type, String terms) {
        super(source);
        this.type = type;
        this.terms = terms;
    }

    public AIContractEvent(Object source, String type, String contractId) {
        super(source);
        this.type = type;
        this.contractId = contractId;
    }

    public AIContractEvent(Object source, String type, String terms, String contractType) {
        super(source);
        this.type = type;
        this.terms = terms;
        this.contractType = contractType;
    }

    public String getType() {
        return type;
    }

    public String getContractId() {
        return contractId;
    }

    public String getTerms() {
        return terms;
    }

    public String getContractType() {
        return contractType;
    }
}
