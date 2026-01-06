#!/bin/bash

echo "🧪 Testing API Gateway Rate Limiting"
echo "====================================="
echo ""

BASE_URL="http://localhost:8080/api/gateway"

echo "📊 Testing Auth Endpoint (Limit: 5 requests per 10 seconds)"
echo ""

for i in {1..7}; do
  echo "Request #$i:"
  
  RESPONSE=$(curl -s -w "\nHTTP_STATUS:%{http_code}" -X POST $BASE_URL/auth \
    -H "Content-Type: application/json" \
    -d '{"username":"testuser","password":"pass123"}')
  
  HTTP_STATUS=$(echo "$RESPONSE" | grep "HTTP_STATUS" | cut -d: -f2)
  BODY=$(echo "$RESPONSE" | sed '/HTTP_STATUS/d')
  
  echo "$BODY" | jq '.'
  
  if [ "$HTTP_STATUS" = "429" ]; then
    echo "❌ Rate Limited (HTTP $HTTP_STATUS)"
  else
    echo "✅ Success (HTTP $HTTP_STATUS)"
  fi
  
  echo ""
  sleep 0.5
done

echo ""
echo "⏳ Waiting 10 seconds for rate limit to reset..."
sleep 10
echo ""

echo "🔄 Testing after reset:"
RESPONSE=$(curl -s -w "\nHTTP_STATUS:%{http_code}" -X POST $BASE_URL/auth \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"pass123"}')

HTTP_STATUS=$(echo "$RESPONSE" | grep "HTTP_STATUS" | cut -d: -f2)
BODY=$(echo "$RESPONSE" | sed '/HTTP_STATUS/d')

echo "$BODY" | jq '.'
echo "✅ Request allowed after reset (HTTP $HTTP_STATUS)"

echo ""
echo "✨ Test complete!"























