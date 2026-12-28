package shop.user;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
class ProfileController {

  static final String STATES =
      "Johor|Kedah|Kelantan|Melaka|Negeri Sembilan|Pahang|Perak|Perlis|Pulau Pinang|Sabah|Sarawak"
          + "|Selangor|Terengganu|Kuala Lumpur|Labuan|Putrajaya";

  private final ProfileRepository profiles;

  ProfileController(ProfileRepository profiles) {
    this.profiles = profiles;
  }

  record ProfileData(
      @NotBlank @Size(max = 100) String name,
      @Pattern(regexp = "|\\+60\\d{8,10}", message = "must be a Malaysian phone number")
          String phone,
      @NotBlank @Size(max = 200) String addressLine1,
      @Size(max = 200) String addressLine2,
      @NotBlank @Size(max = 100) String city,
      @NotBlank @Pattern(regexp = STATES, message = "must be a Malaysian state") String state,
      @NotBlank @Pattern(regexp = "\\d{5}", message = "must be 5 digits") String postcode) {

    ProfileData {
      name = trim(name);
      phone = international(trim(phone));
      addressLine1 = trim(addressLine1);
      addressLine2 = trim(addressLine2);
      city = trim(city);
      state = trim(state);
      postcode = trim(postcode);
    }

    private static String trim(String value) {
      return value == null ? "" : value.strip();
    }

    /** Turns local forms such as 012-345 6789 into +60123456789. */
    private static String international(String phone) {
      var compact = phone.replaceAll("[\\s-]", "");
      return compact.startsWith("0") ? "+6" + compact : compact;
    }
  }

  @GetMapping
  ProfileData show(@AuthenticationPrincipal Caller caller) {
    return profiles
        .findById(caller.id())
        .map(Profile::data)
        .orElseGet(() -> new ProfileData("", "", "", "", "", "", ""));
  }

  @PutMapping
  ProfileData save(@AuthenticationPrincipal Caller caller, @Valid @RequestBody ProfileData body) {
    return profiles.save(new Profile(caller.id(), body)).data();
  }
}
