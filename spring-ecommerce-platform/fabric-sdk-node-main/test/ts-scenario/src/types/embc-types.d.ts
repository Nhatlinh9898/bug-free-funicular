// Type definitions for EMBC modules

declare module '@embc/network' {
    // Re-export all types from fabric-network
    export * from 'fabric-network';
    
    // Explicitly export commonly used types to ensure they're available
    export {
        BlockEvent,
        BlockListener,
        Checkpointer,
        Contract,
        ContractEvent,
        ContractListener,
        DefaultCheckpointers,
        DefaultEventHandlerStrategies,
        DefaultQueryHandlerStrategies,
        EventType,
        Gateway,
        GatewayOptions,
        HsmOptions,
        HsmX509Provider,
        Identity,
        IdentityProvider,
        ListenerOptions,
        Network,
        QueryHandlerFactory,
        Transaction,
        TransactionEvent,
        TransientMap,
        TxEventHandlerFactory,
        Wallet,
        Wallets,
        X509Identity
    } from 'fabric-network';
}

declare module '@embc/common' {
    // Re-export all types from fabric-common
    export * from 'fabric-common';
    
    // Explicitly export commonly used types
    export {
        User,
        MSP,
        Client,
        Channel,
        ChannelPeer,
        ChannelEventHub,
        EventHub,
        Peer,
        Orderer,
        EventService,
        TransactionID,
        utils
    } from 'fabric-common';
}

declare module '@embc/identity' {
    // Re-export all types from fabric-ca-client
    export * from 'fabric-ca-client';
    
    // Explicitly export commonly used types
    export {
        FabricCAClient,
        FabricCAServices,
        IEnrollmentRequest,
        IRegisterRequest,
        IAttributeRequest,
        IAffiliationRequest,
        IIdentityRequest,
        IRevokeRequest
    } from 'fabric-ca-client';
}

// Global type declarations for Node.js
declare namespace NodeJS {
    interface ProcessEnv {
        NODE_ENV: 'development' | 'production' | 'test';
        // Add other environment variables as needed
    }
    
    interface Process {
        env: ProcessEnv;
        cwd(): string;
        exit(code?: number): never;
    }
    
    interface Timeout {
        ref(): Timeout;
        unref(): Timeout;
        hasRef(): boolean;
        refresh(): Timeout;
    }
}

// Declare Node.js globals
declare const process: NodeJS.Process;
declare const setImmediate: (callback: (...args: any[]) => void, ...args: any[]) => any;
declare const clearImmediate: (id: any) => void;
declare const setInterval: (callback: (...args: any[]) => void, ms: number, ...args: any[]) => NodeJS.Timeout;
declare const clearInterval: (intervalId: NodeJS.Timeout) => void;
declare const setTimeout: (callback: (...args: any[]) => void, ms: number, ...args: any[]) => NodeJS.Timeout;
declare const clearTimeout: (timeoutId: NodeJS.Timeout) => void;

declare const Buffer: {
    new (str: string, encoding?: string): Buffer;
    new (size: number): Buffer;
    new (array: Uint8Array): Buffer;
    from(str: string, encoding?: string): Buffer;
    from(array: Uint8Array): Buffer;
    from(array: any[]): Buffer;
    isBuffer(obj: any): obj is Buffer;
    alloc(size: number, fill?: string | Buffer | number, encoding?: string): Buffer;
    allocUnsafe(size: number): Buffer;
    allocUnsafeSlow(size: number): Buffer;
    byteLength(string: string | Buffer | DataView | ArrayBuffer, encoding?: string): number;
    compare(buf1: Uint8Array, buf2: Uint8Array): number;
    concat(buffers: Uint8Array[], totalLength?: number): Buffer;
    prototype: Buffer;
    poolSize: number;
};
