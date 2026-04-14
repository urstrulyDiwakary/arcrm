package com.arcrm.service;

import com.arcrm.model.Car;
import com.arcrm.repository.CarRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CarService {
    @Autowired
    private CarRepository carRepository;

    public List<Car> getAllCars(){
        return carRepository.findAll();
    }

    public Car createCar(Car car){
        return carRepository.save(car);
    }
}
