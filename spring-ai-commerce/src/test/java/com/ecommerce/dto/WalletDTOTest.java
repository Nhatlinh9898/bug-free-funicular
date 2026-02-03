package com.ecommerce.dto;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
public class WalletDTOTest {
    
    private final JacksonTester<WalletDTO> json = new JacksonTester<>();
    
    @Test
    public void testSerialization() throws IOException {
        WalletDTO walletDTO = new WalletDTO();
        walletDTO.setId("123");
        walletDTO.setUserId("user123");
        walletDTO.setBalance(1000.0);
        walletDTO.setCurrency("USD");
        
        JsonContent<WalletDTO> result = json.write(walletDTO);
        
        assertThat(result).extractingJsonPathStringValue("@.id").isEqualTo("123");
        assertThat(result).extractingJsonPathStringValue("@.userId").isEqualTo("user123");
        assertThat(result).extractingJsonPathDoubleValue("@.balance").isEqualTo(1000.0);
        assertThat(result).extractingJsonPathStringValue("@.currency").isEqualTo("USD");
    }
    
    @Test
    public void testDeserialization() throws IOException {
        String json = "{"id":"123","userId":"user123","balance":1000.0,"currency":"USD"}";
        WalletDTO walletDTO = json.parseObject(json);
        
        assertThat(walletDTO).isNotNull();
        assertThat(walletDTO.getId()).isEqualTo("123");
        assertThat(walletDTO.getUserId()).isEqualTo("user123");
        assertThat(walletDTO.getBalance()).isEqualTo(1000.0);
        assertThat(walletDTO.getCurrency()).isEqualTo("USD");
    }
    
    @Test
    public void testEqualsAndHashCode() {
        WalletDTO walletDTO1 = new WalletDTO();
        walletDTO1.setId("123");
        walletDTO1.setUserId("user123");
        
        WalletDTO walletDTO2 = new WalletDTO();
        walletDTO2.setId("123");
        walletDTO2.setUserId("user123");
        
        WalletDTO walletDTO3 = new WalletDTO();
        walletDTO3.setId("456");
        walletDTO3.setUserId("user123");
        
        assertThat(walletDTO1).isEqualTo(walletDTO2);
        assertThat(walletDTO1).isNotEqualTo(walletDTO3);
        assertThat(walletDTO1.hashCode()).isEqualTo(walletDTO2.hashCode());
    }
    
    @Test
    public void testToString() {
        WalletDTO walletDTO = new WalletDTO();
        walletDTO.setId("123");
        walletDTO.setUserId("user123");
        
        String toString = walletDTO.toString();
        assertThat(toString).contains("WalletDTO{id='123'");
        assertThat(toString).contains("userId='user123'");
    }
}
