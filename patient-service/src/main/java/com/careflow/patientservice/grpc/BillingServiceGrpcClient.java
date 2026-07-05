package com.careflow.patientservice.grpc;


import com.careflow.billingservice.grpc.BillingAccountRequest;
import com.careflow.billingservice.grpc.BillingAccountResponse;
import com.careflow.billingservice.grpc.BillingServiceGrpc;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;

@Component
public class BillingServiceGrpcClient {


    @GrpcClient("billing-service")
    private BillingServiceGrpc.BillingServiceBlockingStub billingServiceStub;

    public BillingAccountResponse createBillingAccount(String patientId, String name, String email) {
        BillingAccountRequest request = BillingAccountRequest.newBuilder()
                .setPatientId(patientId)
                .setName(name)
                .setEmail(email)
                .build();

        return billingServiceStub.createBillingAccount(request);
    }

}
