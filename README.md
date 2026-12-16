```
 ____                                   ____                                      
/\  _`\                                /\  _`\                                    
\ \ \/\ \     __    ___ ___     ___    \ \ \/\ \     __   __  __    ____  __  __  
 \ \ \ \ \  /'__`\/' __` __`\  / __`\   \ \ \ \ \  /'__`\/\ \/\ \  /',__\/\ \/\ \ 
  \ \ \_\ \/\  __//\ \/\ \/\ \/\ \L\ \   \ \ \_\ \/\  __/\ \ \_/ |/\__, `\ \ \_\ \
   \ \____/\ \____\ \_\ \_\ \_\ \____/    \ \____/\ \____\\ \___/ \/\____/\ \____/
    \/___/  \/____/\/_/\/_/\/_/\/___/      \/___/  \/____/ \/__/   \/___/  \/___/ 
```

## Run with Docker

Requires Docker to be installed and running. The image is based on Amazon Corretto 21.

Build the image:

```sh
docker build -t demo .
```

Start the container:

```sh
docker run --rm -p 8080:8080 demo
```

In another terminal, check that it responds:

```sh
curl localhost:8080/hello
```

It should return `Hello World`. Press `Ctrl+C` in the container's terminal to stop it.

To use a different local port, change the first number, for example `-p 9090:8080`.
