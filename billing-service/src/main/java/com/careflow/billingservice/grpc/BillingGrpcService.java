package com.careflow.billingservice.grpc;


import com.careflow.billingservice.model.BillingAccount;
import com.careflow.billingservice.repository.BillingAccountRepository;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
public class BillingGrpcService extends BillingServiceGrpc.BillingServiceImplBase{

    private final BillingAccountRepository billingAccountRepository;

    public BillingGrpcService(BillingAccountRepository billingAccountRepository) {
        this.billingAccountRepository = billingAccountRepository;
    }

    @Override
    public void createBillingAccount(BillingAccountRequest req, StreamObserver<BillingAccountResponse> res) {

        BillingAccount account = BillingAccount.create(
                req.getPatientId(),
                req.getName(),
                req.getEmail()
        );

        BillingAccount saved = billingAccountRepository.save(account);

        BillingAccountResponse response = BillingAccountResponse.newBuilder()
                .setAccountId(saved.getId())
                .setStatus(saved.getStatus())
                .build();
        res.onNext(response);
        res.onCompleted();

    }
}
