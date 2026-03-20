# Dev launcher with Oracle Cloud Object Storage configuration
# Fill these values with your OCI tenant information.

$env:OCI_TENANCY_ID = "ocid1.tenancy.oc1..your_tenancy"
$env:OCI_USER_ID = "ocid1.user.oc1..your_user"
$env:OCI_FINGERPRINT = "aa:bb:cc:dd:ee:ff:11:22:33:44:55:66:77:88:99:00"
$env:OCI_PRIVATE_KEY_PATH = "C:/Users/DELL/.oci/oci_api_key.pem"
$env:OCI_REGION = "us-ashburn-1"
$env:OCI_COMPARTMENT_ID = "ocid1.compartment.oc1..your_compartment"
$env:OCI_BUCKET_NAME = "your_bucket_name"
$env:OCI_NAMESPACE = "your_namespace"

# Optional overrides
# $env:OCI_CHUNK_SIZE = "67108864"
# $env:OCI_MAX_RETRIES = "3"
# $env:JWT_SECRET_KEY = "replace_with_a_secure_jwt_secret"

$env:JAVA_HOME = "C:/Program Files/Eclipse Adoptium/jdk-21.0.10.7-hotspot"
$env:Path = "$env:JAVA_HOME/bin;" + $env:Path

Set-Location "$PSScriptRoot"
.\gradlew.bat bootRun --args="--spring.profiles.active=dev"
