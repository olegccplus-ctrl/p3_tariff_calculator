package ru.fastdelivery.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.fastdelivery.domain.common.currency.CurrencyFactory;
import ru.fastdelivery.domain.common.currency.CurrencyPropertiesProvider;
import ru.fastdelivery.domain.delivery.route.DeliveryArea;
import ru.fastdelivery.usecase.TariffCalculateUseCase;
import ru.fastdelivery.usecase.TariffPriceProvider;

/** Определение реализаций бинов для всех модулей приложения */
@Configuration
public class Beans {

  @Bean
  public CurrencyFactory currencyFactory(CurrencyPropertiesProvider currencyProperties) {
    return new CurrencyFactory(currencyProperties);
  }

  @Bean
  public DeliveryArea deliveryArea(
      @Value("${delivery.area.min-latitude}") double minLatitude,
      @Value("${delivery.area.max-latitude}") double maxLatitude,
      @Value("${delivery.area.min-longitude}") double minLongitude,
      @Value("${delivery.area.max-longitude}") double maxLongitude) {
    return new DeliveryArea(minLatitude, maxLatitude, minLongitude, maxLongitude);
  }

  @Bean
  public TariffCalculateUseCase tariffCalculateUseCase(
      TariffPriceProvider prices, DeliveryArea area) {
    return new TariffCalculateUseCase(prices, area);
  }
}
