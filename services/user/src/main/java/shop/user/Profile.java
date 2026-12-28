package shop.user;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
class Profile {
  @Id private Long accountId;
  private String name;
  private String phone;
  private String addressLine1;
  private String addressLine2;
  private String city;
  private String state;
  private String postcode;

  protected Profile() {}

  Profile(long accountId, ProfileController.ProfileData data) {
    this.accountId = accountId;
    this.name = data.name();
    this.phone = data.phone();
    this.addressLine1 = data.addressLine1();
    this.addressLine2 = data.addressLine2();
    this.city = data.city();
    this.state = data.state();
    this.postcode = data.postcode();
  }

  ProfileController.ProfileData data() {
    return new ProfileController.ProfileData(
        name, phone, addressLine1, addressLine2, city, state, postcode);
  }
}
