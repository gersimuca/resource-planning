# 1. Generate CA key and cert
openssl req -new -x509 -keyout ca.key -out ca.crt -days 365 -nodes -subj "/CN=Kafka-CA"
# 2. Generate broker keypair
keytool -genkey -noprompt -alias kafka -keyalg RSA -keystore kafka.keystore.jks -dname "CN=crm-interface-kafka" -storepass changeit -keypass changeit -validity 365
# 3. Create CSR for broker
keytool -certreq -alias kafka -keystore kafka.keystore.jks -file kafka.csr -storepass changeit
# 4. Sign broker CSR with CA
openssl x509 -req -CA ca.crt -CAkey ca.key -in kafka.csr -out kafka.crt -days 365 -CAcreateserial -passin pass:
# 5. Import CA into broker keystore
keytool -import -noprompt -alias CARoot -file ca.crt -keystore kafka.keystore.jks -storepass changeit
# 6. Import signed broker cert
keytool -import -noprompt -alias kafka -file kafka.crt -keystore kafka.keystore.jks -storepass changeit
# 7. Create truststore and import CA
keytool -import -noprompt -alias CARoot -file ca.crt -keystore kafka.truststore.jks -storepass changeit
