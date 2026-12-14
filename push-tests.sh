#!/bin/bash

set -e -o pipefail

IMAGE_NAME=nbank-tests
IMAGE_TAG=${1}

if [ -z "$IMAGE_TAG" ]; then
    echo "Error: Version argument is required"
    exit 1
fi

if [[ ! "$IMAGE_TAG" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
    echo "Error: Invalid version format. Expected MAJOR.MINOR.PATCH"
    exit 1
fi

if [ -f .env ]; then
  source .env
else
  echo "Error: File .env not found"
  exit 1
fi

if [ -z "${DOCKERHUB_TOKEN}" ]; then
  echo "Error: DOCKERHUB_TOKEN not found"
  exit 2
fi

if [ -z "${DOCKERHUB_USERNAME}" ]; then
  echo "Error: DOCKERHUB_USERNAME not found"
  exit 2
fi

echo "${DOCKERHUB_TOKEN}" | \
docker login \
--username "${DOCKERHUB_USERNAME}" \
--password-stdin

FULL_IMAGE_NAME="${DOCKERHUB_USERNAME}/${IMAGE_NAME}:${IMAGE_TAG}"

if ! docker image inspect "${IMAGE_NAME}:latest" > /dev/null 2>&1; then
    echo "Error: Local image ${IMAGE_NAME}:latest not found"
    exit 3
fi

docker tag "${IMAGE_NAME}:latest" "${FULL_IMAGE_NAME}"

docker push "${FULL_IMAGE_NAME}"

echo "Image successfully pushed! To download it, run: docker pull ${FULL_IMAGE_NAME}"