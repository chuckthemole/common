package com.rumpus.common.Controller.Cloud;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

import com.rumpus.common.Cloud.Aws.IAwsS3BucketProperties;
import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;

abstract public class AbstractCloudController
        implements
            ICommonCloudController {

    private static final ICommonLogger LOGGER = CommonLogging
            .createLogger(AbstractCloudController.class);

    @Autowired
    private IAwsS3BucketProperties awsS3BucketProperties;

    public AbstractCloudController() {

    }

    // TODO: think about security. this end point should not be available to the
    // public
    @GetMapping(ICommonCloudController.PATH_AWS_S3_BUCKET_PROPERTIES)
    public ResponseEntity<IAwsS3BucketProperties> getAwsS3BucketProperties() {
        LOGGER.infoLevel("AbstractCloudController::getAwsS3BucketProperties()");
        return new ResponseEntity<IAwsS3BucketProperties>(this.awsS3BucketProperties,
                HttpStatusCode.valueOf(200));
    }
}
