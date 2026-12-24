package com.rumpus.common.User;

import com.rumpus.common.ICommon;
import com.rumpus.common.Builder.CommonStringBuilder;
import com.rumpus.common.Builder.LogBuilder;
import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Model.AbstractModel;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

import java.util.UUID;

/**
 * Abstract Common User
 *
 * @param <USER>
 *            the user type
 * @param <USER_META>
 *            the user meta data type
 */
@MappedSuperclass
@Schema(description = "Abstract Common User - base class for all user types in the application")
public abstract class AbstractCommonUser<USER extends AbstractCommonUser<USER, USER_META>,
        USER_META extends AbstractCommonUserMetaData<USER_META>>
        extends
            AbstractModel<USER, UUID> {

    private static final ICommonLogger LOGGER = CommonLogging
            .createLogger(AbstractCommonUser.class);

    /**
     * The user email
     */
    @Column(name = "email")
    @Schema(description = "The user's email address", example = "user@example.com")
    private String email;

    /**
     * The {@link CommonUserDetails} object. This holds the username, password, and
     * other user details.
     */
    private CommonUserDetails userDetails;

    /**
     * The {@link AbstractCommonUserMetaData} object. TODO: should I move this to
     * AbstractModel?
     */
    private USER_META metaData;

    public AbstractCommonUser(
            UUID userId,
            String email,
            CommonUserDetails userDetails,
            USER_META metaData) {
        this.setId(userId);
        this.email = email;
        this.userDetails = userDetails;
        this.metaData = metaData;
    }

    public CommonUserDetails getUserDetails() {
        if (this.userDetails == null) {
            this.userDetails = CommonUserDetails.createEmptyUserDetails();
        }
        return this.userDetails;
    }

    public void setUserDetails(CommonUserDetails userDetails) {
        if (userDetails == null) {
            this.userDetails = CommonUserDetails.createEmptyUserDetails();
        } else {
            this.userDetails = userDetails;
        }
    }

    public String getUsername() {
        return this.userDetails.getUsername();
    }

    public void setUsername(String name) {
        this.userDetails.setUsername(name);
    }

    public String getEmail() {
        return this.email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getEncodedPassword() {
        return this.userDetails.getPassword();
    }

    public void setEncodedPassword(String password) {
        this.userDetails.setPassword(password);
    }

    public USER_META getMetaData() {
        return this.metaData;
    }

    public void setMetaData(USER_META metaData) {
        this.metaData = metaData;
    }

    @Override
    public String toString() {
        return CommonStringBuilder.buildString(
                "\n Class: ", this.getClass().getSimpleName(), "\n",
                " Id: ", this.getId().toString(), "\n",
                " Username: ", this.getUsername(), "\n",
                " Password: ", this.getEncodedPassword(), "\n",
                " Email: ", this.email, "\n",
                this.metaData.toString());
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        } else if (!(o instanceof AbstractCommonUser)) {
            return false;
        }

        @SuppressWarnings(ICommon.UNCHECKED)
        AbstractCommonUser<USER, USER_META> user = (AbstractCommonUser<USER, USER_META>) o;

        boolean flag = true;
        if (!this.usernameIsEqual(user)) {
            LogBuilder log = LogBuilder.logBuilderFromStringArgs(
                    "\nUsernames are not equal", "\nUser 1: ",
                    this.getUsername(),
                    "\nUser 2: ",
                    user.getUsername());
            LOGGER.infoLevel(log.toString());
            flag = false;
        }
        if (!this.getId().equals(user.getId())) {
            LogBuilder log = LogBuilder.logBuilderFromStringArgs(
                    "\nIds are not equal", "\nUser 1: ",
                    this.getId().toString(),
                    "\nUser 2: ",
                    user.getId().toString());
            LOGGER.infoLevel(log.toString());
            flag = false;
        }
        // TODO need to do some work with passwords. come back to this later for
        // equality - chuck 6/8/2023
        // if(!this.passwordIsEqual(user)) {
        // LogBuilder log = LogBuilder.logBuilderFromStringArgs("\nPasswords are not
        // equal", "\nUser 1: ", this.getPassword(), "\nUser 2: ", user.getPassword());
        // log.info();
        // flag = false;
        // }
        if (!this.emailIsEqual(user)) {
            LogBuilder log = LogBuilder.logBuilderFromStringArgs(
                    "\nEmails are not equal",
                    "\nUser 1: ",
                    this.getEmail(),
                    "\nUser 2: ",
                    user.getEmail());
            LOGGER.infoLevel(log.toString());
            flag = false;
        }
        if (!this.userDetailsIsEqual(user)) {
            LogBuilder log = LogBuilder.logBuilderFromStringArgs(
                    "\nUser Details are not equal",
                    "\nUser 1: ",
                    this.getUserDetails().toString(),
                    "\nUser 2: ",
                    user.getUserDetails().toString());
            LOGGER.infoLevel(log.toString());
            flag = false;
        }
        return flag;
    }

    @Override
    public int compareTo(USER o) {
        return this.getUsername().compareTo(o.getUsername());
    }

    // member values to check for equality
    private boolean usernameIsEqual(AbstractCommonUser<USER, USER_META> user) {
        return this.getUsername().equals(user.getUsername()) ? true : false;
    }

    // TODO check why I have 2 password getters/setters
    private boolean passwordIsEqual(AbstractCommonUser<USER, USER_META> user) {
        return this.getEncodedPassword().equals(user.getEncodedPassword()) ? true : false;
    }

    private boolean emailIsEqual(AbstractCommonUser<USER, USER_META> user) {
        return this.getEmail().equals(user.getEmail()) ? true : false;
    }

    private boolean userDetailsIsEqual(AbstractCommonUser<USER, USER_META> user) {
        return this.getUserDetails().equals(user.getUserDetails()) ? true : false;
    }
}
