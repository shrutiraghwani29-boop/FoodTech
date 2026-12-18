package com.homefoodmaker.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.homefoodmaker.entity.user_address;
import com.homefoodmaker.repository.UserAddressRepository;

@Service
public class useraddressservice {

    private final UserAddressRepository addressRepository;

    public useraddressservice(UserAddressRepository addressRepository) {
        this.addressRepository = addressRepository;
    }

    // Add address for the logged-in customer
    public user_address saveAddress(user_address address, Integer userId) {

        address.setUserId(userId);

        if (Boolean.TRUE.equals(address.getIsDefault())) {
            setOtherAddressesNotDefault(userId);
        }

        if (address.getIsDefault() == null) {
            address.setIsDefault(false);
        }

        return addressRepository.save(address);
    }

    // Get only the logged-in customer's addresses
    public List<user_address> getAllAddresses(Integer userId) {
        return addressRepository.findByUserId(userId);
    }

    // Get one address belonging to the customer
    public user_address getAddressById(Integer addressId, Integer userId) {

        return addressRepository
                .findByAddressIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Address not found."
                ));
    }

    // Delete only the customer's own address
    public void deleteAddress(Integer addressId, Integer userId) {

        user_address address = getAddressById(addressId, userId);

        addressRepository.delete(address);
    }

    // Update only the customer's own address
    public user_address updateAddress(
            Integer addressId,
            user_address updatedAddress,
            Integer userId
    ) {

        user_address existingAddress = getAddressById(addressId, userId);

        existingAddress.setAddressLine(updatedAddress.getAddressLine());
        existingAddress.setCity(updatedAddress.getCity());
        existingAddress.setState(updatedAddress.getState());
        existingAddress.setPincode(updatedAddress.getPincode());

        if (Boolean.TRUE.equals(updatedAddress.getIsDefault())) {
            setOtherAddressesNotDefault(userId);
        }

        existingAddress.setIsDefault(
                Boolean.TRUE.equals(updatedAddress.getIsDefault())
        );

        return addressRepository.save(existingAddress);
    }

    // Ensure only one default address per customer
    private void setOtherAddressesNotDefault(Integer userId) {

        List<user_address> addresses = addressRepository.findByUserId(userId);

        for (user_address address : addresses) {
            address.setIsDefault(false);
        }

        addressRepository.saveAll(addresses);
    }
}