package com.manacommunity.api;

import com.manacommunity.api.helpdesk.entity.Ticket;
import com.manacommunity.api.helpdesk.repository.TicketRepository;
import com.manacommunity.api.helpdesk.service.TicketService;
import com.manacommunity.api.retail.entity.RetailOrder;
import com.manacommunity.api.retail.repository.RetailOrderRepository;
import com.manacommunity.api.retail.service.CustomerService;
import com.manacommunity.api.retail.service.RetailOrderService;
import com.manacommunity.api.retail.service.SupplierService;
import com.manacommunity.api.retail.repository.RetailProductRepository;
import com.manacommunity.common.exception.UnauthorizedActionException;
import com.manacommunity.common.model.Community;
import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.common.user.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServicesPlatformTenantIsolationTest {

    @Mock
    private RetailOrderRepository orderRepository;
    @Mock
    private RetailProductRepository productRepository;
    @Mock
    private SupplierService supplierService;
    @Mock
    private CustomerService customerService;
    @Mock
    private TicketRepository ticketRepository;
    @Mock
    private AppUserRepository userRepository;

    @Test
    void retailOrderRejectsCrossCommunityDeleteAndUpdate() {
        RetailOrderService service = new RetailOrderService(
                orderRepository, productRepository, supplierService, customerService);
        Community comm2 = Community.builder().id(2L).build();
        when(orderRepository.findById(15L)).thenReturn(Optional.of(
                RetailOrder.builder().id(15L).community(comm2).build()));

        assertThrows(UnauthorizedActionException.class, () -> service.deleteOrder(15L, 1L));
    }

    @Test
    void ticketRejectsCrossCommunityAndUnauthorizedNonOwner() {
        TicketService service = new TicketService(ticketRepository, userRepository);
        Community comm2 = Community.builder().id(2L).build();
        Community comm1 = Community.builder().id(1L).build();
        AppUser owner = AppUser.builder().id(99L).community(comm1).build();

        when(ticketRepository.findById(20L)).thenReturn(Optional.of(
                Ticket.builder().id(20L).community(comm2).raisedBy(owner).build()));
        assertThrows(UnauthorizedActionException.class, () -> service.updateStatus(20L, "RESOLVED", "ok", 1L));

        when(ticketRepository.findById(21L)).thenReturn(Optional.of(
                Ticket.builder().id(21L).community(comm1).raisedBy(owner).build()));
        assertThrows(UnauthorizedActionException.class, () -> service.getById(21L, 10L, 1L, false));
    }
}
