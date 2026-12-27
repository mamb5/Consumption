package com.duoshou.diary.user.dto;

import jakarta.validation.constraints.Size;

public class UserProfileUpdateRequest {
    @Size(max = 50)
    private String nickname;
    @Size(max = 255)
    private String avatarUrl;
    @Size(max = 32)
    private String phone;
    private Integer gender;
    @Size(max = 50)
    private String city;
    @Size(max = 50)
    private String province;
    @Size(max = 50)
    private String country;

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Integer getGender() { return gender; }
    public void setGender(Integer gender) { this.gender = gender; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getProvince() { return province; }
    public void setProvince(String province) { this.province = province; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
}
