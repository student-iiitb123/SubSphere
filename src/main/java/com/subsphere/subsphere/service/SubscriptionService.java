package com.subsphere.subsphere.service;

import com.subsphere.subsphere.repository.PlanRepository;
import com.subsphere.subsphere.repository.SubscriptionRepository;
import com.subsphere.subsphere.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class SubscriptionService {


    private final UserRepository userRepository;
    private  final PlanRepository planRepository;
    private  final SubscriptionRepository subscriptionRepository;

    public SubscriptionService(UserRepository userRepository,PlanRepository planRepository,SubscriptionRepository subscriptionRepository){
        this.planRepository = planRepository;
        this.userRepository = userRepository;
        this.subscriptionRepository = subscriptionRepository;
    }


}