import { serve } from "https://deno.land/std@0.224.0/http/server.ts";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers":
    "authorization, x-client-info, apikey, content-type",
};


// =================================================
// SHA-1 Hash
// =================================================

async function createSha1Hash(
  value: string
): Promise<string> {

  const encoder =
    new TextEncoder();

  const data =
    encoder.encode(value);

  const hashBuffer =
    await crypto.subtle.digest(
      "SHA-1",
      data
    );

  const hashArray =
    Array.from(
      new Uint8Array(hashBuffer)
    );

  return hashArray
    .map(
      byte =>
        byte
          .toString(16)
          .padStart(2, "0")
    )
    .join("");
}


// =================================================
// Edge Function
// =================================================

serve(
  async (request) => {

    // =================================================
    // CORS
    // =================================================

    if (
      request.method === "OPTIONS"
    ) {

      return new Response(
        "ok",
        {
          headers:
            corsHeaders
        }
      );
    }


    // =================================================
    // Only POST allowed
    // =================================================

    if (
      request.method !== "POST"
    ) {

      return new Response(
        JSON.stringify({

          success: false,

          error:
            "Method not allowed."

        }),
        {
          status: 405,

          headers: {

            ...corsHeaders,

            "Content-Type":
              "application/json"

          }
        }
      );
    }


    try {

      // =================================================
      // Cloudinary Credentials
      // =================================================

      const cloudName =
        Deno.env.get(
          "CLOUDINARY_CLOUD_NAME"
        );

      const apiKey =
        Deno.env.get(
          "CLOUDINARY_API_KEY"
        );

      const apiSecret =
        Deno.env.get(
          "CLOUDINARY_API_SECRET"
        );


      // =================================================
      // Validate Credentials
      // =================================================

      if (
        !cloudName ||
        !apiKey ||
        !apiSecret
      ) {

        throw new Error(
          "Cloudinary environment variables are not configured."
        );
      }


      // =================================================
      // Read Request Body
      // =================================================

      const body =
        await request.json();

      const publicId =
        body?.publicId;


      // =================================================
      // Validate Public ID
      // =================================================

      if (
        typeof publicId !== "string" ||
        publicId.trim().length === 0
      ) {

        return new Response(
          JSON.stringify({

            success: false,

            error:
              "publicId is required."

          }),
          {
            status: 400,

            headers: {

              ...corsHeaders,

              "Content-Type":
                "application/json"

            }
          }
        );
      }


      // =================================================
      // Clean Public ID
      // =================================================

      const cleanPublicId =
        publicId.trim();


      console.log(
        "CLOUDINARY DELETE PUBLIC ID:",
        cleanPublicId
      );


      // =================================================
      // Timestamp
      // =================================================

      const timestamp =
        Math.floor(
          Date.now() / 1000
        );


      // =================================================
      // Cloudinary Invalidation
      // =================================================

      const invalidate =
        "true";


      // =================================================
      // Signature
      // =================================================

      const signatureString =
        `invalidate=${invalidate}&public_id=${cleanPublicId}&timestamp=${timestamp}${apiSecret}`;


      console.log(
        "CLOUDINARY SIGNATURE PARAMETERS:",
        `invalidate=${invalidate}&public_id=${cleanPublicId}&timestamp=${timestamp}`
      );


      const signature =
        await createSha1Hash(
          signatureString
        );


      // =================================================
      // Cloudinary Destroy Request
      // =================================================

      const formData =
        new URLSearchParams();


      formData.append(
        "public_id",
        cleanPublicId
      );


      formData.append(
        "timestamp",
        timestamp.toString()
      );


      formData.append(
        "api_key",
        apiKey
      );


      formData.append(
        "invalidate",
        invalidate
      );


      formData.append(
        "signature",
        signature
      );


      // =================================================
      // Call Cloudinary
      // =================================================

      const cloudinaryUrl =
        `https://api.cloudinary.com/v1_1/${cloudName}/image/destroy`;


      console.log(
        "CLOUDINARY DELETE REQUEST STARTED"
      );


      const cloudinaryResponse =
        await fetch(
          cloudinaryUrl,
          {
            method: "POST",

            headers: {
              "Content-Type":
                "application/x-www-form-urlencoded"
            },

            body:
              formData
          }
        );


      // =================================================
      // Read Cloudinary Response
      // =================================================

      const cloudinaryResult =
        await cloudinaryResponse.json();


      // =================================================
      // IMPORTANT DEBUG LOG
      // =================================================

      console.log(
        "CLOUDINARY RESPONSE:",
        JSON.stringify(
          cloudinaryResult
        )
      );


      console.log(
        "CLOUDINARY HTTP STATUS:",
        cloudinaryResponse.status
      );


      // =================================================
      // Cloudinary HTTP Error
      // =================================================

      if (
        !cloudinaryResponse.ok
      ) {

        throw new Error(

          cloudinaryResult
            ?.error
            ?.message

          ??
          "Cloudinary deletion failed."

        );
      }


      // =================================================
      // Deletion Result
      // =================================================

      if (
        cloudinaryResult.result !== "ok" &&
        cloudinaryResult.result !== "not found"
      ) {

        throw new Error(

          `Cloudinary deletion failed: ${
            cloudinaryResult.result
              ?? "unknown result"
          }`

        );
      }


      // =================================================
      // Success
      // =================================================

      console.log(
        "CLOUDINARY DELETE SUCCESS:",
        cloudinaryResult.result
      );


      return new Response(

        JSON.stringify({

          success: true,

          result:
            cloudinaryResult.result

        }),

        {

          status: 200,

          headers: {

            ...corsHeaders,

            "Content-Type":
              "application/json"

          }

        }

      );

    } catch (
      error
    ) {

      // =================================================
      // Error Logging
      // =================================================

      console.error(
        "CLOUDINARY DELETION ERROR:",
        error
      );


      // =================================================
      // Error Response
      // =================================================

      return new Response(

        JSON.stringify({

          success: false,

          error:
            error instanceof Error
              ? error.message
              : "Unknown error."

        }),

        {

          status: 500,

          headers: {

            ...corsHeaders,

            "Content-Type":
              "application/json"

          }

        }

      );
    }
  }
);