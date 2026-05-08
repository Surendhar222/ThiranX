package com.thiranx.features.home;

import com.thiranx.data.dto.Employee;

class HomeModel {

    private final HomeView homeView;

    HomeModel(HomeView homeView) {
        this.homeView = homeView;
    }

    void init(Employee staff) {
        if (staff == null || staff.getRole() == null) {
            homeView.showUnauthorized();
            return;
        }
        if (staff.getRole() == Employee.Role.MANAGER) {
            homeView.showManagerMenu();
        } else {
            homeView.showEmployeeMenu();
        }
    }
}