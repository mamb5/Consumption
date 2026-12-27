package com.duoshou.diary.user.dto;

public class UserProfileResponse {
    private final String openid;
    private final String nickname;
    private final String avatarUrl;
    private final String phone;
    private final Integer gender;
    private final String city;
    private final String province;
    private final String country;

    public UserProfileResponse(String openid, String nickname, String avatarUrl, String phone,
                               Integer gender, String city, String province, String country) {
        this.openid = openid;
        this.nickname = nickname;
        this.avatarUrl = avatarUrl;
        this.phone = phone;
        this.gender = gender;
        this.city = city;
        this.province = province;
        this.country = country;
    }

    public String getOpenid() { return openid; }
    public String getNickname() { return nickname; }
    public String getAvatarUrl() { return avatarUrl; }
    public String getPhone() { return phone; }
    public Integer getGender() { return gender; }
    public String getCity() { return city; }
    public String getProvince() { return province; }
    public String getCountry() { return country; }
}
