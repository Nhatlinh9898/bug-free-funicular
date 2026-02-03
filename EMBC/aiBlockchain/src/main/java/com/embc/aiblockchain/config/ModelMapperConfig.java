package com.embc.aiblockchain.config;

import com.embc.aiblockchain.dto.AIModelDTO;
import com.embc.aiblockchain.dto.ModelPurchaseDTO;
import com.embc.aiblockchain.dto.ModelRatingDTO;
import com.embc.aiblockchain.dto.UserDTO;
import com.embc.aiblockchain.model.AIModel;
import com.embc.aiblockchain.model.ModelPurchase;
import com.embc.aiblockchain.model.ModelRating;
import com.embc.aiblockchain.model.User;
import org.modelmapper.AbstractConverter;
import org.modelmapper.Converter;
import org.modelmapper.ModelMapper;
import org.modelmapper.PropertyMap;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * Configuration class for ModelMapper.
 * Defines custom mappings between DTOs and entities.
 */
@Configuration
public class ModelMapperConfig {

    /**
     * Configures and returns a ModelMapper instance with custom mappings.
     * 
     * @return Configured ModelMapper instance
     */
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.getConfiguration()
            .setMatchingStrategy(MatchingStrategies.STRICT)
            .setFieldMatchingEnabled(true)
            .setFieldAccessLevel(org.modelmapper.config.Configuration.AccessLevel.PRIVATE)
            .setSkipNullEnabled(true);

        // Custom type converters
        modelMapper.addConverter(localDateTimeToDate);
        modelMapper.addConverter(dateToLocalDateTime);
        modelMapper.addConverter(bigIntegerToBigDecimal);
        modelMapper.addConverter(bigDecimalToBigInteger);

        // Configure custom mappings
        configureAIModelMappings(modelMapper);
        configureUserMappings(modelMapper);
        configureModelRatingMappings(modelMapper);
        configureModelPurchaseMappings(modelMapper);

        return modelMapper;
    }

    // Custom type converters
    private final Converter<LocalDateTime, Date> localDateTimeToDate = ctx -> 
        ctx.getSource() == null ? null : Date.from(ctx.getSource().atZone(ZoneId.systemDefault()).toInstant());

    private final Converter<Date, LocalDateTime> dateToLocalDateTime = ctx -> 
        ctx.getSource() == null ? null : ctx.getSource().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();

    private final Converter<BigInteger, BigDecimal> bigIntegerToBigDecimal = ctx -> 
        ctx.getSource() == null ? null : new BigDecimal(ctx.getSource());

    private final Converter<BigDecimal, BigInteger> bigDecimalToBigInteger = ctx -> 
        ctx.getSource() == null ? null : ctx.getSource().toBigInteger();

    /**
     * Configures mappings for AIModel and AIModelDTO.
     */
    private void configureAIModelMappings(ModelMapper modelMapper) {
        modelMapper.typeMap(AIModel.class, AIModelDTO.class).addMappings(mapper -> {
            mapper.map(AIModel::getOwner, AIModelDTO::setOwner);
            mapper.map(src -> src.getOwner().getId(), AIModelDTO::setOwnerId);
            mapper.map(src -> src.getOwner().getUsername(), AIModelDTO::setOwnerUsername);
        });

        modelMapper.typeMap(AIModelDTO.class, AIModel.class).addMappings(mapper -> {
            mapper.skip(AIModel::setId);
            mapper.skip(AIModel::setOwner);
            mapper.skip(AIModel::setCreatedAt);
            mapper.skip(AIModel::setUpdatedAt);
        });
    }

    /**
     * Configures mappings for User and UserDTO.
     */
    private void configureUserMappings(ModelMapper modelMapper) {
        modelMapper.typeMap(User.class, UserDTO.class).addMappings(mapper -> {
            mapper.map(User::getRoles, UserDTO::setRoles);
            mapper.map(src -> src.getModels().size(), UserDTO::setModelCount);
        });

        modelMapper.typeMap(UserDTO.class, User.class).addMappings(mapper -> {
            mapper.skip(User::setId);
            mapper.skip(User::setPassword);
            mapper.skip(User::setModels);
            mapper.skip(User::setRatings);
            mapper.skip(User::setPurchases);
            mapper.skip(User::setCreatedAt);
            mapper.skip(User::setUpdatedAt);
        });
    }

    /**
     * Configures mappings for ModelRating and ModelRatingDTO.
     */
    private void configureModelRatingMappings(ModelMapper modelMapper) {
        modelMapper.typeMap(ModelRating.class, ModelRatingDTO.class).addMappings(mapper -> {
            mapper.map(src -> src.getUser().getId(), ModelRatingDTO::setUserId);
            mapper.map(src -> src.getUser().getUsername(), ModelRatingDTO::setUsername);
            mapper.map(src -> src.getModel().getId(), ModelRatingDTO::setModelId);
            mapper.map(src -> src.getModel().getName(), ModelRatingDTO::setModelName);
        });

        modelMapper.typeMap(ModelRatingDTO.class, ModelRating.class).addMappings(mapper -> {
            mapper.skip(ModelRating::setId);
            mapper.skip(ModelRating::setUser);
            mapper.skip(ModelRating::setModel);
            mapper.skip(ModelRating::setCreatedAt);
            mapper.skip(ModelRating::setUpdatedAt);
        });
    }

    /**
     * Configures mappings for ModelPurchase and ModelPurchaseDTO.
     */
    private void configureModelPurchaseMappings(ModelMapper modelMapper) {
        modelMapper.typeMap(ModelPurchase.class, ModelPurchaseDTO.class).addMappings(mapper -> {
            mapper.map(src -> src.getBuyer().getId(), ModelPurchaseDTO::setBuyerId);
            mapper.map(src -> src.getBuyer().getUsername(), ModelPurchaseDTO::setBuyerUsername);
            mapper.map(src -> src.getModel().getId(), ModelPurchaseDTO::setModelId);
            mapper.map(src -> src.getModel().getName(), ModelPurchaseDTO::setModelName);
        });

        modelMapper.typeMap(ModelPurchaseDTO.class, ModelPurchase.class).addMappings(mapper -> {
            mapper.skip(ModelPurchase::setId);
            mapper.skip(ModelPurchase::setBuyer);
            mapper.skip(ModelPurchase::setModel);
            mapper.skip(ModelPurchase::setPurchaseDate);
            mapper.skip(ModelPurchase::setCreatedAt);
            mapper.skip(ModelPurchase::setUpdatedAt);
        });
    }
}
