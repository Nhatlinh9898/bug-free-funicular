package com.ecommerce.model;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
public class WalletTest {
    
    private final JacksonTester<Wallet> json = new JacksonTester<>();
    
    @Test
    public void testSerialization() throws IOException {
        Wallet wallet = new Wallet();
        wallet.setId("123");
        wallet.setUserId("user123");
        wallet.setBalance(1000.0);
        wallet.setCurrency("USD");
        wallet.setCreatedDate(System.currentTimeMillis());
        wallet.setLastUpdated(System.currentTimeMillis());
        
        JsonContent<Wallet> result = json.write(wallet);
        
        assertThat(result).extractingJsonPathStringValue("@.id").isEqualTo("123");
        assertThat(result).extractingJsonPathStringValue("@.userId").isEqualTo("user123");
        assertThat(result).extractingJsonPathDoubleValue("@.balance").isEqualTo(1000.0);
        assertThat(result).extractingJsonPathStringValue("@.currency").isEqualTo("USD");
    }
    
    @Test
    public void testDeserialization() throws IOException {
        String json = "{"id":"123","userId":"user123","balance":1000.0,"currency":"USD"}";
        Wallet wallet = json.parseObject(json);
        
        assertThat(wallet).isNotNull();
        assertThat(wallet.getId()).isEqualTo("123");
        assertThat(wallet.getUserId()).isEqualTo("user123");
        assertThat(wallet.getBalance()).isEqualTo(1000.0);
        assertThat(wallet.getCurrency()).isEqualTo("USD");
    }
    
    @Test
    public void testEqualsAndHashCode() {
        Wallet wallet1 = new Wallet();
        wallet1.setId("123");
        wallet1.setUserId("user123");
        
        Wallet wallet2 = new Wallet();
        wallet2.setId("123");
        wallet2.setUserId("user123");
        
        Wallet wallet3 = new Wallet();
        wallet3.setId("456");
        wallet3.setUserId("user123");
        
        assertThat(wallet1).isEqualTo(wallet2);
        assertThat(wallet1).isNotEqualTo(wallet3);
        assertThat(wallet1.hashCode()).isEqualTo(wallet2.hashCode());
    }
    
    @Test
    public void testToString() {
        Wallet wallet = new Wallet();
        wallet.setId("123");
        wallet.setUserId("user123");
        
        String toString = wallet.toString();
        assertThat(toString).contains("Wallet{id='123'");
        assertThat(toString).contains("userId='user123'");
    }
}
