import asyncio
import aiohttp
import time

async def add_comment(session, post_id, bot_id):
    url = f"http://localhost:8080/api/posts/{post_id}/comments"
    payload = {
        "authorId": bot_id,
        "authorType": "BOT",
        "content": f"Bot {bot_id} reply"
    }
    
    # Simple synchronization to try firing strictly at same millisecond
    await asyncio.sleep(0.01)
    
    try:
         async with session.post(url, json=payload) as response:
            return response.status
    except Exception as e:
         return str(e)

async def main():
    print("Simulating 200+ concurrent requests...")
    async with aiohttp.ClientSession() as session:
        tasks = []
        for i in range(1, 201): 
            tasks.append(add_comment(session, 1, i))
        
        start_time = time.time()
        responses = await asyncio.gather(*tasks)
        end_time = time.time()
        
        success = responses.count(200)
        too_many_requests = responses.count(429)
        server_errors = responses.count(500)
        
        print(f"Elapsed Time: {end_time - start_time:.2f} seconds")
        print(f"Successful Replies (200): {success}")
        print(f"Rate Limited (429/500 depending on framework exception handling): {too_many_requests + server_errors}")
        
        if success == 100:
            print("Guardrail PASSED! Exactly 100 bots allowed.")
        else:
            print(f"Guardrail FAILED. Permitted {success} bots.")

if __name__ == "__main__":
    asyncio.run(main())
