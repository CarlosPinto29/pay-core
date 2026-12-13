package com.paycore.ms_orders.domain.ports.in;

import com.paycore.ms_orders.domain.model.Order;

public interface HandlePaymentReturnUseCase {

    Order handleReturn(String tokenWs);
}
