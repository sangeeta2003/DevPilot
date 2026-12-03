package devpilot.backend.security;

import devpilot.backend.entity.User;
import devpilot.backend.service.UserService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GithubOAuth2UserService
        implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final UserService userService;

    private final DefaultOAuth2UserService delegate =
            new DefaultOAuth2UserService();

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest)
            throws OAuth2AuthenticationException {

        // 1. Fetch GitHub user details
        OAuth2User githubUser = delegate.loadUser(userRequest);

        // 2. Extract GitHub access token
        String accessToken =
                userRequest.getAccessToken().getTokenValue();

        // 3. Extract granted scopes
        String scopes = userRequest.getAccessToken().getScopes() != null
                ? String.join(",", userRequest.getAccessToken().getScopes())
                : "read:user,repo";

        // 4. Save or update user in database
        User user = userService.upsertFromGithub(
                githubUser.getAttributes(),
                accessToken,
                scopes
        );

        // 5. Return custom application principal
        return new AppUserPrincipal(user, githubUser.getAttributes());
    }
}