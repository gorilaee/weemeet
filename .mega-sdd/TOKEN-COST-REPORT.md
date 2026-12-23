# Token cost report (cost-weighted)

- **Raw tokens:** 10.9M (10,871,823)
- **Cost-weighted:** 1.6M (1,584,252) cost-equivalent input tokens
- **Overstatement:** raw is **6.86x** the real cost (cache_read bills 0.1x; output 5x). Judge spend by the cost-weighted number.

| Token type | weight | raw | cost-weighted |
|---|---:|---:|---:|
| input_tokens | x1.00 | 399,545 | 399,545 |
| cache_creation_input_tokens | x1.25 | 0 | 0 |
| cache_read_input_tokens | x0.10 | 10,444,221 | 1,044,422 |
| output_tokens | x5.00 | 28,057 | 140,285 |

## By skill (cost-weighted, descending)

| Skill | turns | raw | cost-weighted | % of cost |
|---|---:|---:|---:|---:|
| mega-sdd:mega-sdd | 115 | 10,871,823 | 1,584,252 | 100.0% |

> Cost weights are Opus price ratios relative to 1 uncached input token (input x1, cache_creation x1.25, cache_read x0.1, output x5). The cost-weighted total is a price-faithful unit, not a raw count.
