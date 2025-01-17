FROM envoyproxy/envoy:v1.21.0

COPY envoy.yaml /etc/envoy/envoy.yaml

EXPOSE 8083

CMD ["envoy", "-c", "/etc/envoy/envoy.yaml"]