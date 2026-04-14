package com.arcrm.service.impl;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arcrm.model.Form;
import com.arcrm.repository.FormRepository;

import java.util.List;
import java.util.Optional;

@Service
public class FormService {

    @Autowired
    private FormRepository formRepository;

    public List<Form> getAllForms() {
        return formRepository.findAll();
    }

    public Optional<Form> getFormByName(String name) {
        return formRepository.findById(name);
    }

    public Form saveForm(Form form) {
        return formRepository.save(form);
    }

    public void deleteForm(String name) {
        formRepository.deleteById(name);
    }
    
}