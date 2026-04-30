package se.yrgo.services.customers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.yrgo.domain.Call;
import se.yrgo.domain.Customer;

public class CustomerManagementMockImpl implements CustomerManagementService {
    private HashMap<String, Customer> customerMap;

    public CustomerManagementMockImpl() {
        customerMap = new HashMap<String, Customer>();
        customerMap.put("OB74", new Customer("OB74", "Fargo Ltd", "some notes"));
        customerMap.put("NV10", new Customer("NV10", "North Ltd", "some other notes"));
        customerMap.put("RM210", new Customer("RM210", "River Ltd", "some more notes"));
        System.out.println("USING mock SERVICE");
    }


    @Override
    public void newCustomer(Customer newCustomer) {
        if (!customerMap.containsKey(newCustomer.getCustomerId())) {
            customerMap.put(newCustomer.getCustomerId(), newCustomer);
        }
    }

    @Override
    public void updateCustomer(Customer changedCustomer) {
        customerMap.put(changedCustomer.getCustomerId(), changedCustomer);
    }

    @Override
    public void deleteCustomer(Customer oldCustomer) {
        if (customerMap.containsKey(oldCustomer.getCustomerId())) {
            customerMap.remove(oldCustomer.getCustomerId());
        }
    }

    @Override
    public Customer findCustomerById(String customerId) throws CustomerNotFoundException {
        Customer foundCustomer = customerMap.get(customerId);
        if (foundCustomer == null) {
            throw new CustomerNotFoundException();
        }
        return foundCustomer;
    }

    @Override
    public List<Customer> findCustomersByName(String name) {
        return customerMap.values()
                .stream()
                .filter(customer -> customer.getCompanyName().toLowerCase().equals(name.toLowerCase()))
                .toList();
    }

    @Override
    public List<Customer> getAllCustomers() {
        return customerMap.values()
                .stream()
                .toList();
    }

    @Override
    public Customer getFullCustomerDetail(String customerId) throws CustomerNotFoundException {
        Customer foundCustomer = customerMap.get(customerId);
        if (foundCustomer == null) {
            throw new CustomerNotFoundException();
        }
        return foundCustomer;
    }

    @Override
    public void recordCall(String customerId, Call callDetails) throws CustomerNotFoundException {
        Customer customer = customerMap.get(customerId);
        if (customer == null) {
            throw new CustomerNotFoundException();
        }
        customer.addCall(callDetails);
    }

}
