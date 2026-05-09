package com.mobotechnology.cvmaker.module.form.about.model;

import java.io.Serializable;

/**
 * Created by bpn on 11/22/16.
 */
public class AboutModel implements Serializable {

    private String name,lastName, profession, phone, email, country, city, streetAddress, day, month, year, aboutYourself, userProfilePicUri;

    public AboutModel() {

    }

    public AboutModel(String name, String lastName, String profession, String phone, String email, String country, String city, String streetAddress, String day, String month, String year, String aboutYourself, String userProfilePicUri) {
        this.name = name;
        this.lastName = lastName;
        this.profession = profession;
        this.phone = phone;
        this.email = email;
        this.country = country;
        this.city = city;
        this.streetAddress = streetAddress;
        this.day = day;
        this.month = month;
        this.year = year;
        this.aboutYourself = aboutYourself;
        this.userProfilePicUri = userProfilePicUri;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getProfession() {
        return profession;
    }

    public void setProfession(String profession) {
        this.profession = profession;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getStreetAddress() {
        return streetAddress;
    }

    public void setStreetAddress(String streetAddress) {
        this.streetAddress = streetAddress;
    }

    public String getDay() {
        return day;
    }

    public void setDay(String day) {
        this.day = day;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public String getYear() {
        return year;
    }

    public void setYear(String year) {
        this.year = year;
    }

    public String getAboutYourself() {
        return aboutYourself;
    }

    public void setAboutYourself(String aboutYourself) {
        this.aboutYourself = aboutYourself;
    }

    public String getUserProfilePicUri() {
        return userProfilePicUri;
    }

    public void setUserProfilePicUri(String userProfilePicUri) {
        this.userProfilePicUri = userProfilePicUri;
    }

    public boolean isAllFieldsEmpty() {

        if (name.isEmpty() &&
                profession.isEmpty() &&
                phone.isEmpty() &&
                email.isEmpty() &&
                country.isEmpty() &&
                city.isEmpty() &&
                streetAddress.isEmpty() &&
                day.isEmpty() &&
                month.isEmpty() &&
                year.isEmpty() &&
                aboutYourself.isEmpty() &&
                userProfilePicUri.isEmpty()) {
            return true;
        } else {
            return false;
        }

    }

    public boolean isAnyFieldsEmpty() {

        try {
            if (name.isEmpty() ||
                    profession.isEmpty() ||
                    phone.isEmpty() ||
                    email.isEmpty() ||
                    country.isEmpty() ||
                    city.isEmpty() ||
                    streetAddress.isEmpty() ||
                    day.isEmpty() ||
                    month.isEmpty() ||
                    year.isEmpty() ||
                    aboutYourself.isEmpty() ||
                    userProfilePicUri.isEmpty()) {
                return true;
            } else {
                return false;
            }
        }catch (Exception ex){
            ex.printStackTrace();
            return true;
        }


    }
}
