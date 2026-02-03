package com.embc.aiblockchain.contract;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Future;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.Bool;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.Utf8String;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.RemoteCall;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tx.Contract;
import org.web3j.tx.TransactionManager;
import org.web3j.tx.gas.ContractGasProvider;

/**
 * This is the generated contract wrapper for AIModelMarketplace.sol
 */
@SuppressWarnings("rawtypes")
public class AIModelMarketplace extends Contract {
    private static final String BINARY = "<COMPILED_BINARY>";

    public static final String FUNC_MODELS = "models";
    public static final String FUNC_MODELCOUNT = "modelCount";
    public static final String FUNC_GETMODELS = "getModels";
    public static final String FUNC_GETUSERMODELS = "getUserModels";
    public static final String FUNC_LISTMODEL = "listModel";
    public static final String FUNC_PURCHASEMODEL = "purchaseModel";

    @Deprecated
    protected AIModelMarketplace(String contractAddress, Web3j web3j, Credentials credentials, BigInteger gasPrice, BigInteger gasLimit) {
        super(BINARY, contractAddress, web3j, credentials, gasPrice, gasLimit);
    }

    protected AIModelMarketplace(String contractAddress, Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider) {
        super(BINARY, contractAddress, web3j, credentials, contractGasProvider);
    }

    @Deprecated
    protected AIModelMarketplace(String contractAddress, Web3j web3j, TransactionManager transactionManager, BigInteger gasPrice, BigInteger gasLimit) {
        super(BINARY, contractAddress, web3j, transactionManager, gasPrice, gasLimit);
    }

    protected AIModelMarketplace(String contractAddress, Web3j web3j, TransactionManager transactionManager, ContractGasProvider contractGasProvider) {
        super(BINARY, contractAddress, web3j, transactionManager, contractGasProvider);
    }

    public RemoteCall<TransactionReceipt> listModel(String name, String description, String modelHash, BigInteger price) {
        final Function function = new Function(
                FUNC_LISTMODEL, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.Utf8String(name), 
                new org.web3j.abi.datatypes.Utf8String(description), 
                new org.web3j.abi.datatypes.Utf8String(modelHash), 
                new org.web3j.abi.datatypes.generated.Uint256(price)), 
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteCall<TransactionReceipt> purchaseModel(BigInteger id, BigInteger amount, String buyerAddress) {
        final Function function = new Function(
                FUNC_PURCHASEMODEL, 
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(id),
                new org.web3j.abi.datatypes.generated.Uint256(amount)),
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteCall<BigInteger> modelCount() {
        final Function function = new Function(FUNC_MODELCOUNT, 
                Arrays.<Type>asList(), 
                Arrays.<TypeReference<?>>asList(new TypeReference<Uint256>() {}));
        return executeRemoteCallSingleValueReturn(function, BigInteger.class);
    }

    public RemoteCall<AIModelData> models(BigInteger param0) {
        final Function function = new Function(FUNC_MODELS,
                Arrays.<Type>asList(new org.web3j.abi.datatypes.generated.Uint256(param0)),
                Arrays.<TypeReference<?>>asList(
                        new TypeReference<Uint256>() {},
                        new TypeReference<Utf8String>() {},
                        new TypeReference<Utf8String>() {},
                        new TypeReference<Utf8String>() {},
                        new TypeReference<Uint256>() {},
                        new TypeReference<Address>() {},
                        new TypeReference<Bool>() {}));
        return new RemoteCall<AIModelData>(
            new RemoteCall.SingleCall<AIModelData>() {
                @Override
                public AIModelData call() throws Exception {
                    List<Type> results = executeCallMultipleValueReturn(function);
                    return new AIModelData(
                        (BigInteger) results.get(0).getValue(),
                        (String) results.get(1).getValue(),
                        (String) results.get(2).getValue(),
                        (String) results.get(3).getValue(),
                        (BigInteger) results.get(4).getValue(),
                        (String) results.get(5).getValue(),
                        (Boolean) results.get(6).getValue());
                }
            });
    }

    public static RemoteCall<AIModelMarketplace> deploy(Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider) {
        return deployRemoteCall(AIModelMarketplace.class, web3j, credentials, contractGasProvider, BINARY, "");
    }

    @Deprecated
    public static RemoteCall<AIModelMarketplace> deploy(Web3j web3j, Credentials credentials, BigInteger gasPrice, BigInteger gasLimit) {
        return deployRemoteCall(AIModelMarketplace.class, web3j, credentials, gasPrice, gasLimit, BINARY, "");
    }

    public static RemoteCall<AIModelMarketplace> deploy(Web3j web3j, TransactionManager transactionManager, ContractGasProvider contractGasProvider) {
        return deployRemoteCall(AIModelMarketplace.class, web3j, transactionManager, contractGasProvider, BINARY, "");
    }

    @Deprecated
    public static RemoteCall<AIModelMarketplace> deploy(Web3j web3j, TransactionManager transactionManager, BigInteger gasPrice, BigInteger gasLimit) {
        return deployRemoteCall(AIModelMarketplace.class, web3j, transactionManager, gasPrice, gasLimit, BINARY, "");
    }

    public static AIModelMarketplace load(String contractAddress, Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider) {
        return new AIModelMarketplace(contractAddress, web3j, credentials, contractGasProvider);
    }

    @Deprecated
    public static AIModelMarketplace load(String contractAddress, Web3j web3j, Credentials credentials, BigInteger gasPrice, BigInteger gasLimit) {
        return new AIModelMarketplace(contractAddress, web3j, credentials, gasPrice, gasLimit);
    }

    public static AIModelMarketplace load(String contractAddress, Web3j web3j, TransactionManager transactionManager, ContractGasProvider contractGasProvider) {
        return new AIModelMarketplace(contractAddress, web3j, transactionManager, contractGasProvider);
    }

    @Deprecated
    public static AIModelMarketplace load(String contractAddress, Web3j web3j, TransactionManager transactionManager, BigInteger gasPrice, BigInteger gasLimit) {
        return new AIModelMarketplace(contractAddress, web3j, transactionManager, gasPrice, gasLimit);
    }

    public static class AIModelData {
        public BigInteger id;
        public String name;
        public String description;
        public String modelHash;
        public BigInteger price;
        public String owner;
        public Boolean isAvailable;

        public AIModelData(BigInteger id, String name, String description, String modelHash, BigInteger price, String owner, Boolean isAvailable) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.modelHash = modelHash;
            this.price = price;
            this.owner = owner;
            this.isAvailable = isAvailable;
        }
    }
}
