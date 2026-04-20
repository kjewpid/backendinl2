package se.yrgo.dataaccess;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import se.yrgo.domain.Call;
import se.yrgo.domain.Customer;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLOutput;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CustomerDaoJdbcTemplateImpl implements CustomerDao {
    private static final String INSERT_SQL = "INSERT INTO CUSTOMER(customerId, companyName, email, telephone, notes) VALUES (?,?,?,?,?)";
    private static final String GET_BY_ID_SQL = "SELECT * FROM CUSTOMER WHERE customerId=?";
    private static final String GET_BY_NAME_SQL = "SELECT * FROM CUSTOMER WHERE companyName=?";
    private static final String UPDATE_SQL = "UPDATE CUSTOMER SET companyName=?, email=?, telephone=?, notes=? WHERE customerId=?";
    private static final String DELETE_SQL = "DELETE FROM CUSTOMER WHERE customerId=?";
    private static final String GET_ALL_CUSTOMERS_SQL = "SELECT * FROM CUSTOMER";
    private static final String GET_ALL_CALLS_BY_ID_SQL = "SELECT * FROM TBL_CALL WHERE customerId=?";
    private static final String INSERT_INTO_CALLS_SQL = "INSERT INTO TBL_CALL(customerId, timeAndDate, notes) VALUES (?,?,?)";

    private JdbcTemplate jdbcTemplate;

    public CustomerDaoJdbcTemplateImpl(JdbcTemplate template) {
        this.jdbcTemplate = template;
    }

    public void createTables() {
        jdbcTemplate.execute(
                """
                        CREATE TABLE IF NOT EXISTS CUSTOMER (
                            customerId VARCHAR(20) PRIMARY KEY,
                            companyName VARCHAR(100),
                            email VARCHAR(100),
                            telephone VARCHAR(50),
                            notes VARCHAR(255)
                        );
                        """
        );

        jdbcTemplate.execute(
                """
                        CREATE TABLE IF NOT EXISTS TBL_CALL (
                            id INTEGER IDENTITY PRIMARY KEY, 
                            customerId VARCHAR(20),
                            timeAndDate TIMESTAMP,
                            notes VARCHAR(255)
                        );
                        """);
    }

    @Override
    public void create(Customer customer) {
        jdbcTemplate.update(INSERT_SQL,
                customer.getCustomerId(),
                customer.getCompanyName(),
                customer.getEmail(),
                customer.getTelephone(),
                customer.getNotes());
    }

    @Override
    public Customer getById(String customerId) throws RecordNotFoundException {
        try {
            Customer customerFoundById = jdbcTemplate.queryForObject(
                    GET_BY_ID_SQL,
                    new CustomerRowMapper(),
                    customerId
            );
            return customerFoundById;
        } catch (EmptyResultDataAccessException e) {
            throw new RecordNotFoundException();
        }
    }

    @Override
    public List<Customer> getByName(String name) {
        List<Customer> customersByName = jdbcTemplate.query(
                GET_BY_NAME_SQL,
                new CustomerRowMapper(),
                name
        );
        return customersByName;
    }

    @Override
    public void update(Customer customerToUpdate) throws RecordNotFoundException {
        int rowsAffected = jdbcTemplate.update(
                UPDATE_SQL,
                customerToUpdate.getCompanyName(),
                customerToUpdate.getEmail(),
                customerToUpdate.getTelephone(),
                customerToUpdate.getNotes(),
                customerToUpdate.getCustomerId()
        );

        if (rowsAffected == 0) {
            throw new RecordNotFoundException();
        }
    }

    @Override
    public void delete(Customer oldCustomer) throws RecordNotFoundException {
        int rowsAffected = jdbcTemplate.update(
                DELETE_SQL,
                oldCustomer.getCustomerId()
        );

        if (rowsAffected == 0) {
            throw new RecordNotFoundException();
        }
    }

    @Override
    public List<Customer> getAllCustomers() {
        return jdbcTemplate.query(
                GET_ALL_CUSTOMERS_SQL,
                new CustomerRowMapper()
        );
    }

    @Override
    public Customer getFullCustomerDetail(String customerId) throws RecordNotFoundException {
        Customer customer = getById(customerId);
        List<Call> calls = jdbcTemplate.query(
                GET_ALL_CALLS_BY_ID_SQL,
                new CallRowMapper(),
                customerId
        );

        customer.setCalls(calls);
        return customer;

    }

    @Override
    public void addCall(Call newCall, String customerId) throws RecordNotFoundException {
        getById(customerId);
        jdbcTemplate.update(INSERT_INTO_CALLS_SQL,
                customerId,
                newCall.getTimeAndDate(),
                newCall.getNotes());
    }
}

class CustomerRowMapper implements RowMapper<Customer> {
    @Override
    public Customer mapRow(ResultSet rs, int rowNum) throws SQLException {
        String customerId = rs.getString("customerId");
        String companyName = rs.getString("companyName");
        String email = rs.getString("email");
        String telephone = rs.getString("telephone");
        String notes = rs.getString("notes");
        return new Customer(customerId, companyName, email, telephone, notes);
    }
}

class CallRowMapper implements RowMapper<Call> {
    @Override
    public Call mapRow(ResultSet rs, int rowNum) throws SQLException {
        Date date = rs.getTimestamp("timeAndDate");
        String notes = rs.getString("notes");
        return new Call(notes, date);
    }
}
