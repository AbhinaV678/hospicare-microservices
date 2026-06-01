#!/bin/bash
set -e # Stops the script if any command fails

echo "Attempting to clean up old stack (if it exists)..."
# The '|| true' ensures the script doesn't crash if this is the first deployment
aws --endpoint-url=http://localhost:4566 cloudformation delete-stack \
    --stack-name patient-management || true

echo "Deploying new infrastructure to MiniStack..."
# Updated to point to the new ministack.template.json file
aws --endpoint-url=http://localhost:4566 cloudformation deploy \
    --stack-name patient-management \
    --template-file "./cdk.out/ministack.template.json"

echo "=========================================================="
echo "DEPLOYMENT SUCCESSFUL"
echo "=========================================================="
echo "API Gateway Route established via AWS Fargate."
echo "Your microservices are securely mapped and actively listening."
echo ""
echo "Test your endpoints at:  http://api.patient-management.cloud.localtest.me:4004"
echo "=========================================================="