package com.arcrm.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arcrm.model.FacebookData;
import com.arcrm.repository.FacebookDataRepository;

@Service
public class FacebookDataService {
    @Autowired
    private FacebookDataRepository facebookDataRepository;

    public FacebookData saveFacebookData(FacebookData facebookData) {
        return facebookDataRepository.save(facebookData);
    }
    public List<FacebookData> getFacebookData() {
        return facebookDataRepository.findAll();
    }
    public void deleteFacebookData(String id) {
        facebookDataRepository.deleteById(id);
    }

    public FacebookData getFacebookDataById(String id) {
        return facebookDataRepository.findById(id).orElseThrow(() -> new RuntimeException("Facebook data not found"));
    }
}
